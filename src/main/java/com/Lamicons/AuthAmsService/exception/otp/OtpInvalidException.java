package com.Lamicons.AuthAmsService.exception.otp;

/**
 * Exception thrown when provided OTP is invalid or incorrect.
 * Part of the custom exception hierarchy for OTP operations.
 */
public class OtpInvalidException extends RuntimeException {
    
    private final String email;
    private final int remainingAttempts;
    
    public OtpInvalidException(String email, int remainingAttempts) {
        super(String.format("Invalid OTP for email: %s. Remaining attempts: %d", email, remainingAttempts));
        this.email = email;
        this.remainingAttempts = remainingAttempts;
    }
    
    public OtpInvalidException(String email, int remainingAttempts, String message) {
        super(message);
        this.email = email;
        this.remainingAttempts = remainingAttempts;
    }
    
    public String getEmail() {
        return email;
    }
    
    public int getRemainingAttempts() {
        return remainingAttempts;
    }
}