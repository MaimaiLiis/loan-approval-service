package com.pank.loan_approval_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pank.loan_approval_service.entity.LoanPayment;
import com.pank.loan_approval_service.entity.LoanRequest;
import com.pank.loan_approval_service.entity.LoanStatus;
import com.pank.loan_approval_service.entity.SystemConfiguration;
import com.pank.loan_approval_service.repository.LoanPaymentRepository;
import com.pank.loan_approval_service.repository.LoanRequestRepository;
import com.pank.loan_approval_service.repository.SystemConfigurationRepository;
import com.pank.loan_approval_service.util.PersonalCodeUtil;

@Service
public class LoanService {
    private final LoanRequestRepository loanRepository;
    private final SystemConfigurationRepository configRepository;
    private final LoanPaymentRepository paymentRepository;

    public LoanService(LoanRequestRepository loanRepository, SystemConfigurationRepository configRepository, LoanPaymentRepository paymentRepository) {
        this.loanRepository = loanRepository;
        this.configRepository = configRepository;
        this.paymentRepository = paymentRepository;
    }

    public LoanRequest processLoanRequest(LoanRequest request) {
        PersonalCodeUtil.validate(request.getPersonalCode());
        LocalDate birthDate = PersonalCodeUtil.getBirthDateFromPersonalCode(request.getPersonalCode());
        
        // 1. Birthdate cannot be in the future
        if (birthDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Error: Birthdate cannot be in the future/Sünniaeg ei saa olla tulevikus.");
        }

        // 2. Adult? Warning if under 18, but do not reject
        int currentAge = java.time.Period.between(birthDate, LocalDate.now()).getYears();
        if (currentAge < 18) {
            System.out.println("WARNING: Applicant is underage: " + currentAge);
        }

        // 1. Dynamic parameters from db.
        // 1.1. Dynamic max age from db
        int maxAge = Integer.parseInt(configRepository.findById("MAX_AGE_LIMIT")
            .map(SystemConfiguration::getValue)
            .orElse("70")); // Default value
        
        // 1.2. Dynamic Euribori (and margin) from db
        String euriborValue = configRepository.findById("EURIBOR_6M")
                .map(SystemConfiguration::getValue)
                .orElse("3.5"); // Defult value

        String marginValue = configRepository.findById("LOAN_INTEREST_MARGIN")
            .map(SystemConfiguration::getValue)
            .orElse("2.5"); // Default value

        // 1.3. Optional dynamic max loan amount from db
        Optional<SystemConfiguration> config = configRepository.findById("MAX_LOAN_AMOUNT");
        if (config.isPresent()) {
            BigDecimal maxAmount = new BigDecimal(config.get().getValue());
            if (request.getLoanAmount().compareTo(maxAmount) > 0) {
                request.setStatus(LoanStatus.REJECTED);
                request.setRejectionReason("AMOUNT_EXCEEDS_LIMIT");
                return saveInitialRequest(request);
            }
        }

        // 2. Verify age (request.getBirthDate()!!!)
        if (currentAge > maxAge) {
            request.setStatus(LoanStatus.REJECTED);
            request.setRejectionReason("CUSTOMER_TOO_OLD");
            return saveInitialRequest(request);
        } else {
            request.setStatus(LoanStatus.STARTED);
        }

        // 3. Fill data
        request.setEuriborRate(new BigDecimal(euriborValue));
        request.setInterestMargin(new BigDecimal(marginValue));
        request.setStatus(LoanStatus.STARTED); //Initial status    

        LoanRequest savedRequest = saveInitialRequest(request);
        generatePaymentSchedule(savedRequest);

        savedRequest.setStatus(LoanStatus.IN_REVIEW); //status after generating payment schedule, before final approval
        return loanRepository.save(savedRequest);
    }

    private LoanRequest saveInitialRequest(LoanRequest request) {
        if (request.getId() == null) {
            request.setId(UUID.randomUUID());
        }
        if (request.getCreatedAt() == null) {
            request.setCreatedAt(LocalDateTime.now());
        }
        return loanRepository.save(request);
    }

    public List<LoanRequest> getAllLoans() {
        return loanRepository.findAll();
    }  


    private void generatePaymentSchedule(LoanRequest request) {
        BigDecimal loanAmount = request.getLoanAmount();
        int periodMonths = request.getLoanPeriodMonths();
    
        BigDecimal annualRate = request.getEuriborRate().add(request.getInterestMargin());
    
        BigDecimal monthlyRate = annualRate.divide(new BigDecimal("100"), 10, RoundingMode.HALF_UP)
            .divide(new BigDecimal("12"), 10, RoundingMode.HALF_UP);

        // Annuity formula: A = P * (r(1+r)^n) / ((1+r)^n - 1) & calculation
        double r = monthlyRate.doubleValue();
        double n = periodMonths;
        double p = loanAmount.doubleValue();
    
        double monthlyPaymentAmount = p * (r * Math.pow(1 + r, n)) / (Math.pow(1 + r, n) - 1);
        BigDecimal monthlyPayment = new BigDecimal(monthlyPaymentAmount).setScale(2, RoundingMode.HALF_UP);

        LocalDate paymentDate = LocalDate.now(); // 1st payment date is now
        BigDecimal remainingBalance = loanAmount;

        for (int i = 1; i <= periodMonths; i++) {
            LoanPayment payment = new LoanPayment();
            payment.setId(UUID.randomUUID());
            payment.setLoanRequest(request);
            payment.setPaymentDate(paymentDate);
            payment.setPaymentAmount(monthlyPayment);
        
            BigDecimal interestPart = remainingBalance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principalPart = monthlyPayment.subtract(interestPart);
            remainingBalance = remainingBalance.subtract(principalPart);

            payment.setInterestAmount(interestPart);
            payment.setPrincipalAmount(principalPart);
            payment.setRemainingBalance(remainingBalance.max(BigDecimal.ZERO));

            paymentRepository.save(payment);
        
            paymentDate = paymentDate.plusMonths(1);
        }
    }   
}
