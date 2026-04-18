package com.pank.loan_approval_service.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // 1. Business errors
   @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBusinessException(IllegalArgumentException ex) {
        return createErrorResponse("VALIDATION_ERROR", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(LoanRequestNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(LoanRequestNotFoundException ex) {
        // MUUDATUS: Kasutame Map-i, mitte vigast ErrorResponse objekti
        return createErrorResponse("RESOURCE_NOT_FOUND", ex.getMessage(), HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(InvalidLoanStatusException.class)
    public ResponseEntity<Map<String, String>> handleInvalidLoanStatus(InvalidLoanStatusException ex) {
        // MUUDATUS: Ühtlustatud Map-i peale
        return createErrorResponse("INVALID_STATUS_TRANSITION", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(LoanAlreadyActiveException.class)
    public ResponseEntity<Map<String, String>> handleActiveLoan(LoanAlreadyActiveException ex) {
        return createErrorResponse("ERROR_ACTIVE_LOAN_EXISTS", ex.getMessage(), HttpStatus.BAD_REQUEST);
    }
    
    // @Valid error (BEAN validation)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getAllErrors().get(0).getDefaultMessage();
        return createErrorResponse("VALIDATION_ERROR", errorMessage, HttpStatus.BAD_REQUEST);
    }

    // 2. Technical errors
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        return createErrorResponse("TECHNICAL_ERROR", "Süsteemne viga. Palun proovige hiljem uuesti.", HttpStatus.INTERNAL_SERVER_ERROR);
    }

    //Helper
    private ResponseEntity<Map<String, String>> createErrorResponse(String type, String message, HttpStatus status) {
        Map<String, String> error = new HashMap<>();
        error.put("type", type);
        error.put("message", message);
        return new ResponseEntity<>(error, status);
    }
}