package com.pank.loan_approval_service.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pank.loan_approval_service.entity.LoanRequest;
import com.pank.loan_approval_service.service.LoanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(
    origins = "*", 
    allowedHeaders = "*", 
    methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.PATCH, RequestMethod.OPTIONS}
)
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<LoanRequest> getAllLoans() {
        return loanService.getAllLoans();
    }

    @PostMapping("/apply")
    public LoanRequest createLoan(@Valid @RequestBody LoanRequest loanRequest) {
        return loanService.processLoanRequest(loanRequest);
    }

    @PatchMapping("/{id}/reject")
    public LoanRequest rejectLoan(@PathVariable UUID id, @RequestParam String reason) {
        return loanService.rejectLoan(id, reason);
    }

    @PatchMapping("/{id}/approve")
    public LoanRequest approveLoan(@PathVariable UUID id) {
        return loanService.approveLoan(id);
    }

}