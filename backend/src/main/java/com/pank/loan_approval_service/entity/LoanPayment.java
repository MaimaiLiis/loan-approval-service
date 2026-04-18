package com.pank.loan_approval_service.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonBackReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "loan_payment_schedule")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoanPayment {
    @Id
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "loan_request_id", nullable = false)
    @JsonBackReference
    private LoanRequest loanRequest;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    @Column(name = "payment_amount", nullable = false)
    private BigDecimal paymentAmount;   

    @Column(name = "principal_amount", nullable = false)
    private BigDecimal principalAmount;     

    @Column(name = "interest_amount", nullable = false)
    private BigDecimal interestAmount; 

    @Column(name = "remaining_balance", nullable = false)
    private BigDecimal remainingBalance;
}