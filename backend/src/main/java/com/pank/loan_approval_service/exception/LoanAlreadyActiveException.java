package com.pank.loan_approval_service.exception;

public class LoanAlreadyActiveException extends RuntimeException {
    public LoanAlreadyActiveException(String message) {
        super(message);
    }
}