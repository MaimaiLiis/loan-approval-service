package com.pank.loan_approval_service.exception;

public class LoanRequestNotFoundException extends RuntimeException {
    public LoanRequestNotFoundException(String message) {
        super(message);
    }
}
