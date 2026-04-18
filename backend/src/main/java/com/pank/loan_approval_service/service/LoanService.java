package com.pank.loan_approval_service.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.pank.loan_approval_service.entity.LoanPayment;
import com.pank.loan_approval_service.entity.LoanRequest;
import com.pank.loan_approval_service.entity.LoanStatus;
import com.pank.loan_approval_service.entity.SystemConfiguration;
import com.pank.loan_approval_service.exception.InvalidLoanStatusException;
import com.pank.loan_approval_service.exception.LoanAlreadyActiveException;
import com.pank.loan_approval_service.exception.LoanRequestNotFoundException;
import com.pank.loan_approval_service.repository.LoanRequestRepository;
import com.pank.loan_approval_service.repository.SystemConfigurationRepository;
import com.pank.loan_approval_service.util.PersonalCodeUtil;

@Service
public class LoanService {
    private final LoanRequestRepository loanRepository;
    private final SystemConfigurationRepository configRepository;
  

    public LoanService(LoanRequestRepository loanRepository, SystemConfigurationRepository configRepository) {
        this.loanRepository = loanRepository;
        this.configRepository = configRepository;
    }

    public LoanRequest processLoanRequest(LoanRequest request) {
        //Check for existing application with same personal code and active status
        boolean hasActiveLoan = loanRepository.existsByPersonalCodeAndStatusIn(
            request.getPersonalCode(), 
            List.of(LoanStatus.IN_REVIEW, LoanStatus.APPROVED)
        );

        if (hasActiveLoan) {
            throw new LoanAlreadyActiveException("Client already has an acvtive loan application/Kliendil on juba aktiivne taotlus.");
        }

        request.setFirstName(formatName(request.getFirstName()));
        request.setLastName(formatName(request.getLastName()));
        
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
            .map(SystemConfiguration::getValue).orElse("70")); // Default value
        
        // 1.2. Dynamic Euribori from db
        BigDecimal dbEuribor = new BigDecimal(configRepository.findById("EURIBOR_6M")
            .map(SystemConfiguration::getValue)
            .orElse("3.5"));

        if (request.getEuriborRate() != null && request.getEuriborRate().compareTo(dbEuribor) != 0) {
            throw new IllegalArgumentException("Euribor value is given by the bank. The valid rate from Database is: " + dbEuribor);
        }
        request.setEuriborRate(dbEuribor);

        // 1.3. Optional dynamic max loan amount from db
        configRepository.findById("MAX_LOAN_AMOUNT").ifPresent(config -> {
            BigDecimal maxAmount = new BigDecimal(config.getValue());
            if (request.getLoanAmount().compareTo(maxAmount) > 0) {
                throw new IllegalArgumentException("Loan amount exceeds the maximum allowed limit of / Laenutaotlus ületab lubatud piiri " + maxAmount + " EUR");
            }
        });

        //Margin must be provided and non-negative
        if (request.getInterestMargin() == null || request.getInterestMargin().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest margin must be provided and non-negative.");
        }
        
        // 2. Verify age (request.getBirthDate()!!!)
        if (currentAge > maxAge) {
            request.setStatus(LoanStatus.REJECTED);
            request.setRejectionReason("CUSTOMER_TOO_OLD");
            return prepareAndSave(request);
        } 

        request.setStatus(LoanStatus.STARTED); //Initial status

        if (request.getId() == null) {
            request.setId(UUID.randomUUID());
        }
        if (request.getCreatedAt() == null) {
            request.setCreatedAt(LocalDateTime.now());
        }

        generatePaymentSchedule(request);

        request.setStatus(LoanStatus.IN_REVIEW); //status after generating payment schedule, before final approval
        return loanRepository.save(request);
    }

    private LoanRequest prepareAndSave(LoanRequest request) {
        if (request.getId() == null) request.setId(UUID.randomUUID());
        if (request.getCreatedAt() == null) request.setCreatedAt(LocalDateTime.now());
        return loanRepository.save(request);
    }

    public List<LoanRequest> getAllLoans() {
        return loanRepository.findAll();
    }  

    public String formatName(String name) {
        if (name == null || name.isBlank()) return name;
        String clean = name.trim().replaceAll("\\s+", " ");
        // Split names
        String[] parts = clean.split("(?<=[ -])|(?=[ -])");
        StringBuilder formattedName = new StringBuilder();
        for (String part : parts) {
            if (part.equals(" ") || part.equals("-")) {
                formattedName.append(part);
            } else if (!part.isEmpty()) {
            // Capitalise fist letter and lowercase the rest
                formattedName.append(part.substring(0, 1).toUpperCase())
                    .append(part.substring(1).toLowerCase());
            }
        }
        return formattedName.toString();
    }

    private void generatePaymentSchedule(LoanRequest request) {
        BigDecimal loanAmount = request.getLoanAmount();
        int periodMonths = request.getLoanPeriodMonths();
        BigDecimal annualRate = request.getEuriborRate().add(request.getInterestMargin());

        //empty list 
        if (request.getPayments() == null) {
            request.setPayments(new ArrayList<>());
        }

        // Handle zero or negative interest case
        if (annualRate.compareTo(BigDecimal.ZERO) <= 0) {
            calculateZeroInterestSchedule(request, loanAmount, periodMonths); 
            return;
        }
    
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
            BigDecimal principalPart;

            if (i == periodMonths) { //last payment adjustment to ensure full repayment
                principalPart = remainingBalance;
                payment.setPaymentAmount(principalPart.add(interestPart));
            } else {
                principalPart = monthlyPayment.subtract(interestPart);
            }
            remainingBalance = remainingBalance.subtract(principalPart);

            payment.setInterestAmount(interestPart);
            payment.setPrincipalAmount(principalPart);
            payment.setRemainingBalance(remainingBalance.max(BigDecimal.ZERO));

            request.getPayments().add(payment); //add to list, but not jet save
            paymentDate = paymentDate.plusMonths(1);
        }
   //save request with payments cascade
    }   
    
    private void calculateZeroInterestSchedule(LoanRequest request, BigDecimal loanAmount, int periodMonths) {
        BigDecimal monthlyPayment = loanAmount.divide(new BigDecimal(periodMonths), 2, RoundingMode.HALF_UP);
        LocalDate paymentDate = LocalDate.now();
        BigDecimal remainingBalance = loanAmount;

        for (int i = 1; i <= periodMonths; i++) {
            LoanPayment payment = new LoanPayment();
            payment.setId(UUID.randomUUID());
            payment.setLoanRequest(request);
            payment.setPaymentDate(paymentDate);
            payment.setInterestAmount(BigDecimal.ZERO);

            BigDecimal principalPart;
            if (i == periodMonths) {
            //last payment = remaining balance
                principalPart = remainingBalance;
                payment.setPaymentAmount(principalPart);
            } else {
                principalPart = monthlyPayment;
                payment.setPaymentAmount(monthlyPayment);
            }

            remainingBalance = remainingBalance.subtract(principalPart);
            payment.setPrincipalAmount(principalPart);
            payment.setRemainingBalance(remainingBalance.max(BigDecimal.ZERO));

            request.getPayments().add(payment);
            paymentDate = paymentDate.plusMonths(1);
        }
    }

    public LoanRequest approveLoan(UUID id) {
        LoanRequest request = loanRepository.findById(id)
            .orElseThrow(() -> new LoanRequestNotFoundException("Loan request not found with id: " + id));
        //allow to change status only if status is IN_REVIEW
        if (request.getStatus() != LoanStatus.IN_REVIEW) {
             throw new InvalidLoanStatusException("Only loan requests IN_REVIEW can be approved. Current status of this loan: " + request.getStatus());
        }
        request.setStatus(LoanStatus.APPROVED);
        return loanRepository.save(request);
    }

    public LoanRequest rejectLoan(UUID id, String reason) {
        LoanRequest request = loanRepository.findById(id)
            .orElseThrow(() -> new LoanRequestNotFoundException("Loan request not found with id: " + id));
        
        //allow to change status only if status is IN_REVIEW
        if (request.getStatus() != LoanStatus.IN_REVIEW) {
            throw new InvalidLoanStatusException("Only loan requests IN_REVIEW can be rejected. Current status of this loan: " + request.getStatus());
        }
        
        request.setStatus(LoanStatus.REJECTED);
        request.setRejectionReason(reason);
        return loanRepository.save(request);
    }
}
