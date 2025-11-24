package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.exception.otp.OtpExpiredException;
import com.Lamicons.AuthAmsService.exception.otp.OtpInvalidException;
import com.Lamicons.AuthAmsService.exception.otp.RateLimitExceededException;
import com.Lamicons.AuthAmsService.exception.otp.TooManyOtpAttemptsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

/**
 * Enterprise-grade OTP service for handling OTP operations.
 * Uses Redis for storage with TTL and implements comprehensive security.
 */
@Slf4j
@Service
public class OtpAuthService {
    
    private final RedisTemplate<String, String> otpRedisTemplate;
    private final RedisTemplate<String, Integer> rateLimitRedisTemplate;
    private final SecureRandom secureRandom;
    
    // Configuration values
    @Value("${app.otp.length:6}")
    private int otpLength;
    
    @Value("${app.otp.ttl-minutes:5}")
    private long otpTtlMinutes;
    
    @Value("${app.otp.max-attempts:5}")
    private int maxOtpAttempts;
    
    @Value("${app.otp.rate-limit.max-requests:3}")
    private int maxOtpRequests;
    
    @Value("${app.otp.rate-limit.window-minutes:10}")
    private long rateLimitWindowMinutes;
    
    // Redis key prefixes
    private static final String OTP_KEY_PREFIX = "otp:";
    private static final String OTP_ATTEMPT_KEY_PREFIX = "otp_attempt:";
    private static final String OTP_RATE_LIMIT_KEY_PREFIX = "otp_rate_limit:";
    
    public OtpAuthService(@Qualifier("otpRedisTemplate") RedisTemplate<String, String> otpRedisTemplate,
                          @Qualifier("rateLimitRedisTemplate") RedisTemplate<String, Integer> rateLimitRedisTemplate) {
        this.otpRedisTemplate = otpRedisTemplate;
        this.rateLimitRedisTemplate = rateLimitRedisTemplate;
        this.secureRandom = new SecureRandom();
    }
    
    /**
     * Generate and store OTP for the given email
     * 
     * @param email the user's email
     * @return the generated OTP
     * @throws RateLimitExceededException if rate limit is exceeded
     */
    public String generateOtp(String email) {
        log.info("OtpAuthService :: generateOtp() :: Generating OTP for email: {}", email);
        
        // Check rate limit
        checkRateLimit(email);
        
        // Generate OTP
        String otp = generateSecureOtp();
        
        // Store OTP in Redis
        String otpKey = OTP_KEY_PREFIX + email;
        otpRedisTemplate.opsForValue().set(otpKey, otp, Duration.ofMinutes(otpTtlMinutes));
        
        // Reset attempt counter when new OTP is generated
        String attemptKey = OTP_ATTEMPT_KEY_PREFIX + email;
        rateLimitRedisTemplate.delete(attemptKey);
        
        // Increment rate limit counter
        incrementRateLimitCounter(email);
        
        log.info("OtpAuthService :: generateOtp() :: OTP generated and stored for email: {} with TTL: {} minutes", 
                email, otpTtlMinutes);
        
        return otp;
    }
    
    /**
     * Verify OTP for the given email
     * 
     * @param email the user's email
     * @param providedOtp the OTP provided by user
     * @return true if OTP is valid
     * @throws OtpExpiredException if OTP has expired
     * @throws OtpInvalidException if OTP is invalid
     * @throws TooManyOtpAttemptsException if too many attempts made
     */
    public boolean verifyOtp(String email, String providedOtp) {
        log.info("OtpAuthService :: verifyOtp() :: Verifying OTP for email: {}", email);
        
        // Check if too many attempts have been made
        checkAttemptLimit(email);
        
        // Get stored OTP
        String otpKey = OTP_KEY_PREFIX + email;
        String storedOtp = otpRedisTemplate.opsForValue().get(otpKey);
        
        if (storedOtp == null) {
            log.warn("OtpAuthService :: verifyOtp() :: OTP not found or expired for email: {}", email);
            throw new OtpExpiredException(email, "OTP has expired or does not exist");
        }
        
        // Increment attempt counter
        incrementAttemptCounter(email);
        
        // Verify OTP
        if (!storedOtp.equals(providedOtp)) {
            int remainingAttempts = getRemainingAttempts(email);
            log.warn("OtpAuthService :: verifyOtp() :: Invalid OTP for email: {}. Remaining attempts: {}", 
                    email, remainingAttempts);
            throw new OtpInvalidException(email, remainingAttempts);
        }
        
        // OTP is valid - clean up
        invalidateOtp(email);
        
        log.info("OtpAuthService :: verifyOtp() :: OTP verified successfully for email: {}", email);
        return true;
    }
    
    /**
     * Invalidate OTP and related data for the given email
     */
    public void invalidateOtp(String email) {
        log.info("OtpAuthService :: invalidateOtp() :: Invalidating OTP for email: {}", email);
        
        String otpKey = OTP_KEY_PREFIX + email;
        String attemptKey = OTP_ATTEMPT_KEY_PREFIX + email;
        
        otpRedisTemplate.delete(otpKey);
        rateLimitRedisTemplate.delete(attemptKey);
        
        log.info("OtpAuthService :: invalidateOtp() :: OTP invalidated for email: {}", email);
    }
    
    /**
     * Generate cryptographically secure OTP
     */
    private String generateSecureOtp() {
        StringBuilder otp = new StringBuilder();
        for (int i = 0; i < otpLength; i++) {
            otp.append(secureRandom.nextInt(10));
        }
        return otp.toString();
    }
    
    /**
     * Check rate limit for OTP generation
     */
    private void checkRateLimit(String email) {
        String rateLimitKey = OTP_RATE_LIMIT_KEY_PREFIX + email;
        Integer currentCount = rateLimitRedisTemplate.opsForValue().get(rateLimitKey);
        
        if (currentCount != null && currentCount >= maxOtpRequests) {
            Long ttl = rateLimitRedisTemplate.getExpire(rateLimitKey);
            long resetTimeMinutes = ttl != null ? ttl / 60 : rateLimitWindowMinutes;
            
            log.warn("OtpAuthService :: checkRateLimit() :: Rate limit exceeded for email: {}. Count: {}", 
                    email, currentCount);
            throw new RateLimitExceededException(email, maxOtpRequests, rateLimitWindowMinutes, resetTimeMinutes);
        }
    }
    
    /**
     * Increment rate limit counter
     */
    private void incrementRateLimitCounter(String email) {
        String rateLimitKey = OTP_RATE_LIMIT_KEY_PREFIX + email;
        Integer currentCount = rateLimitRedisTemplate.opsForValue().get(rateLimitKey);
        
        if (currentCount == null) {
            rateLimitRedisTemplate.opsForValue().set(rateLimitKey, 1, Duration.ofMinutes(rateLimitWindowMinutes));
        } else {
            rateLimitRedisTemplate.opsForValue().increment(rateLimitKey);
        }
    }
    
    /**
     * Check attempt limit for OTP verification
     */
    private void checkAttemptLimit(String email) {
        String attemptKey = OTP_ATTEMPT_KEY_PREFIX + email;
        Integer currentAttempts = rateLimitRedisTemplate.opsForValue().get(attemptKey);
        
        if (currentAttempts != null && currentAttempts >= maxOtpAttempts) {
            log.warn("OtpAuthService :: checkAttemptLimit() :: Too many attempts for email: {}. Count: {}", 
                    email, currentAttempts);
            throw new TooManyOtpAttemptsException(email, maxOtpAttempts, otpTtlMinutes);
        }
    }
    
    /**
     * Increment attempt counter
     */
    private void incrementAttemptCounter(String email) {
        String attemptKey = OTP_ATTEMPT_KEY_PREFIX + email;
        Integer currentAttempts = rateLimitRedisTemplate.opsForValue().get(attemptKey);
        
        if (currentAttempts == null) {
            rateLimitRedisTemplate.opsForValue().set(attemptKey, 1, Duration.ofMinutes(otpTtlMinutes));
        } else {
            rateLimitRedisTemplate.opsForValue().increment(attemptKey);
        }
    }
    
    /**
     * Get remaining attempts for the email
     */
    private int getRemainingAttempts(String email) {
        String attemptKey = OTP_ATTEMPT_KEY_PREFIX + email;
        Integer currentAttempts = rateLimitRedisTemplate.opsForValue().get(attemptKey);
        return maxOtpAttempts - (currentAttempts != null ? currentAttempts : 0);
    }
}