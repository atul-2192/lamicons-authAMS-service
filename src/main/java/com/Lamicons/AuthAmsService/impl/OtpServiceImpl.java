package com.Lamicons.AuthAmsService.impl;

import com.Lamicons.AuthAmsService.entity.OtpToken;
import com.Lamicons.AuthAmsService.exception.OtpException;
import com.Lamicons.AuthAmsService.repository.OtpTokenRepository;
import com.Lamicons.AuthAmsService.service.OtpService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

/**
 * Implementation of OtpService for managing OTP operations.
 * Handles OTP generation, verification, and cleanup.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OtpServiceImpl implements OtpService {

    private final OtpTokenRepository otpTokenRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${otp.expiry-minutes:5}")
    private int otpExpiryMinutes;

    @Value("${otp.length:6}")
    private int otpLength;

    private final SecureRandom random = new SecureRandom();

    @Override
    @Transactional
    public OtpToken generateOtp(String email, String universityId) {
        log.info("Generating OTP for email: {} and universityId: {}", email, universityId);

        // Generate numeric OTP
        String otp = generateNumericOtp();
        
        // Hash the OTP for storage
        String hashedOtp = passwordEncoder.encode(otp);
        
        // Calculate expiry time
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(otpExpiryMinutes);

        // Mark previous tokens as verified to invalidate them
        otpTokenRepository.markPreviousTokensAsVerified(email, universityId);

        // Create new OTP token
        OtpToken otpToken = OtpToken.builder()
                .email(email)
                .universityId(universityId)
                .otpHash(hashedOtp)
                .expiresAt(expiryTime)
                .verified(false)
                .build();

        OtpToken savedToken = otpTokenRepository.save(otpToken);
        
        // Log OTP for development/testing (separate microservice handles email sending)
        logOtp(email, otp);
        
        log.info("OTP generated successfully for email: {}", email);
        return savedToken;
    }

    @Override
    @Transactional
    public OtpToken verifyOtp(String email, String universityId, String otp) {
        log.info("Verifying OTP for email: {} and universityId: {}", email, universityId);

        // Find valid OTP token
        OtpToken otpToken = otpTokenRepository.findValidToken(email, universityId, LocalDateTime.now())
                .orElseThrow(() -> {
                    log.error("No valid OTP found for email: {} and universityId: {}", email, universityId);
                    return new OtpException.OtpExpiredException();
                });

        // Verify OTP against stored hash
        if (!passwordEncoder.matches(otp, otpToken.getOtpHash())) {
            log.error("Invalid OTP provided for email: {}", email);
            throw new OtpException.InvalidOtpException();
        }

        // Mark OTP as verified
        otpToken.markAsVerified();
        OtpToken verifiedToken = otpTokenRepository.save(otpToken);
        
        log.info("OTP verified successfully for email: {}", email);
        return verifiedToken;
    }

    @Override
    public void sendOtp(String email, String otp) {
        // This method is kept for interface compliance but logs only
        // Separate microservice handles actual email sending
        logOtp(email, otp);
    }

    /**
     * Log OTP for development/testing purposes
     * In production, a separate microservice handles email sending
     */
    private void logOtp(String email, String otp) {
        log.info("=== OTP GENERATED ===");
        log.info("Email: {}", email);
        log.info("OTP Code: {}", otp);
        log.info("Expires in: {} minutes", otpExpiryMinutes);
        log.info("Note: Email sending handled by separate microservice");
        log.info("====================");
    }

    @Override
    @Transactional
    public void cleanupExpiredTokens() {
        log.info("Cleaning up expired OTP tokens");
        
        LocalDateTime now = LocalDateTime.now();
        
        // Delete expired tokens
        otpTokenRepository.deleteExpiredTokens(now);
        
        // Delete old verified tokens (older than 24 hours)
        LocalDateTime cutoffDate = now.minusHours(24);
        otpTokenRepository.deleteOldVerifiedTokens(cutoffDate);
        
        log.info("Expired OTP tokens cleanup completed");
    }

    /**
     * Generate a numeric OTP of specified length
     */
    private String generateNumericOtp() {
        StringBuilder otp = new StringBuilder();
        
        for (int i = 0; i < otpLength; i++) {
            otp.append(random.nextInt(10));
        }
        
        return otp.toString();
    }
}