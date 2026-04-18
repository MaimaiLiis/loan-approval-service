package com.pank.loan_approval_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Entity
@Table(name = "loan_request")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanRequest {
    @Id
    private UUID id;
    
    @OneToMany(mappedBy = "loanRequest", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<LoanPayment> payments;

    @NotBlank(message = "Error: First name mandatory.")
    @Size(max = 32, message = "Error: First name too long.")
    @Pattern(regexp = "^[a-zA-ZõäöüÕÄÖÜŠŽšž \\-]+$", message = "Name should contain letters and dash.")
    @Column(name = "first_name", nullable = false, length = 32)
    private String firstName;
    
    @NotBlank(message = "Error: Last name mandatory.")
    @Size(max = 32, message = "Error: Last name too long.")
    @Pattern(regexp = "^[a-zA-ZõäöüÕÄÖÜŠŽšž \\-]+$", message = "Name should contain letters and dash.")
    @Column(name = "last_name", nullable = false, length = 32)
    private String lastName;

    @NotNull(message = "Error: Personal code mandatory.")
    @Column(name = "personal_code", nullable = false, length = 11)
    private String personalCode;

    @NotNull(message = "Error: Loan amount mandatory.")
    @Min(value = 5000, message = "Minimal loan amount is 5000 euros")
    @Column(name = "loan_amount", nullable = false)
    private BigDecimal loanAmount;

    @NotNull(message = "Error: Loan period mandatory.")
    @Min(value = 6, message = "Minimal period is 6 months")
    @Max(value = 360, message = "Maximum period is 360 months")
    @Column(name = "loan_period_months", nullable = false)
    private Integer loanPeriodMonths;

    @NotNull(message = "Error: Interest margin mandatory.")
    @DecimalMin(value = "0.0", message = "Interest margin cannot be negative")
    @Column(name = "interest_margin", nullable = false)
    private BigDecimal interestMargin;

    @NotNull(message = "Error: Euribor rate mandatory.")
    @Column(name = "euribor_rate", nullable = false)
    private BigDecimal euriborRate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private LoanStatus status;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

}