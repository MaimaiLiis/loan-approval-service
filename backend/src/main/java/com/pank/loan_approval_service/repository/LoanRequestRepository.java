package com.pank.loan_approval_service.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pank.loan_approval_service.entity.LoanRequest;
import com.pank.loan_approval_service.entity.LoanStatus;

@Repository
public interface LoanRequestRepository extends JpaRepository<LoanRequest, UUID> {
    // save(), findById(), delete() ...
    boolean existsByPersonalCodeAndStatusIn(String personalCode, List<LoanStatus> statuses);
}