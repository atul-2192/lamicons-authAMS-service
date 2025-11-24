package com.Lamicons.AuthAmsService.exception.otp;

/**
 * Exception thrown when too many OTP verification attempts are made.
 * Part of the custom exception hierarchy for OTP operations.
 */
public class TooManyOtpAttemptsException extends RuntimeException {
    
    private final String email;
    private final int maxAttempts;
    private final long blockTimeMinutes;
    
    public TooManyOtpAttemptsException(String email, int maxAttempts, long blockTimeMinutes) {
        super(String.format("Too many OTP attempts for email: %s. Maximum %d attempts allowed. Blocked for %d minutes.", 
                email, maxAttempts, blockTimeMinutes));
        this.email = email;
        this.maxAttempts = maxAttempts;
        this.blockTimeMinutes = blockTimeMinutes;
    }
    
    public TooManyOtpAttemptsException(String email, int maxAttempts, long blockTimeMinutes, String message) {
        super(message);
        this.email = email;
        this.maxAttempts = maxAttempts;
        this.blockTimeMinutes = blockTimeMinutes;
    }
    
    public String getEmail() {
        return email;
    }
    
    public int getMaxAttempts() {
        return maxAttempts;
    }
    
    public long getBlockTimeMinutes() {
        return blockTimeMinutes;
    }
}