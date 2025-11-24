package com.Lamicons.AuthAmsService.exception.otp;

/**
 * Exception thrown when OTP has expired.
 * Part of the custom exception hierarchy for OTP operations.
 */
public class OtpExpiredException extends RuntimeException {
    
    private final String email;
    
    public OtpExpiredException(String email) {
        super("OTP has expired for email: " + email);
        this.email = email;
    }
    
    public OtpExpiredException(String email, String message) {
        super(message);
        this.email = email;
    }
    
    public String getEmail() {
        return email;
    }
}