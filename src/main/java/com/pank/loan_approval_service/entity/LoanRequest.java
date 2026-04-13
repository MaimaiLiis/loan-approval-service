package com.pank.loan_approval_service.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "loan_request")
@Getter
@Setter
public class LoanRequest {
    @Id
    private UUID id;
    
    @NotBlank(message = "Error: First name mandatory/Eesnimi on kohustuslik.")
    @Size(max = 32, message = "Error: First name too long/Eesnimi on liiga pikk.")
    @Column(name = "first_name", nullable = false, length = 32)
    private String firstName;
    
    @NotBlank(message = "Error: Last name mandatory/Perekonnanimi on kohustuslik.")
    @Size(max = 32, message = "Error: Last name too long/Perekonnanimi on liiga pikk.")
    @Column(name = "last_name", nullable = false, length = 32)
    private String lastName;

    @Column(name = "personal_code", nullable = false, length = 11)
    private String personalCode;

    @Min(value = 5000, message = "Minimaalne laenusumma on 5000 eurot")
    @Column(name = "loan_amount", nullable = false)
    private BigDecimal loanAmount;

    @Min(value = 6, message = "Minimaalne periood on 6 kuud")
    @Max(value = 360, message = "Maksimaalne periood on 360 kuud")
    @Column(name = "loan_period_months", nullable = false)
    private Integer loanPeriodMonths;

    @DecimalMin(value = "0.0", message = "Intressimarginaal ei tohi olla negatiivne")
    @Column(name = "interest_margin", nullable = false)
    private BigDecimal interestMargin;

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