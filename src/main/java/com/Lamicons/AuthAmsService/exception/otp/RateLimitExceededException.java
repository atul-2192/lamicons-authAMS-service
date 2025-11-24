package com.Lamicons.AuthAmsService.exception.otp;

/**
 * Exception thrown when rate limit for OTP sending is exceeded.
 * Part of the custom exception hierarchy for OTP operations.
 */
public class RateLimitExceededException extends RuntimeException {
    
    private final String email;
    private final int maxRequests;
    private final long windowMinutes;
    private final long resetTimeMinutes;
    
    public RateLimitExceededException(String email, int maxRequests, long windowMinutes, long resetTimeMinutes) {
        super(String.format("Rate limit exceeded for email: %s. Maximum %d requests allowed per %d minutes. Try again in %d minutes.", 
                email, maxRequests, windowMinutes, resetTimeMinutes));
        this.email = email;
        this.maxRequests = maxRequests;
        this.windowMinutes = windowMinutes;
        this.resetTimeMinutes = resetTimeMinutes;
    }
    
    public RateLimitExceededException(String email, int maxRequests, long windowMinutes, long resetTimeMinutes, String message) {
        super(message);
        this.email = email;
        this.maxRequests = maxRequests;
        this.windowMinutes = windowMinutes;
        this.resetTimeMinutes = resetTimeMinutes;
    }
    
    public String getEmail() {
        return email;
    }
    
    public int getMaxRequests() {
        return maxRequests;
    }
    
    public long getWindowMinutes() {
        return windowMinutes;
    }
    
    public long getResetTimeMinutes() {
        return resetTimeMinutes;
    }
}