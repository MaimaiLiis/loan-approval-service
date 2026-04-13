package com.pank.loan_approval_service.controller;

import com.pank.loan_approval_service.entity.LoanRequest;
import com.pank.loan_approval_service.service.LoanService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @GetMapping
    public List<LoanRequest> getAllLoans() {
        return loanService.getAllLoans();
    }

    @PostMapping
    public LoanRequest createLoan(@RequestBody LoanRequest loanRequest) {
        return loanService.processLoanRequest(loanRequest);
    }
}