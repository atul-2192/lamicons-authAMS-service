package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.entity.OtpToken;

/**
 * Service interface for OTP (One-Time Password) operations.
 * Handles OTP generation, validation, and management.
 */
public interface OtpService {

    /**
     * Generate and send OTP for the given email and university ID
     * 
     * @param email the user's email address
     * @param universityId the user's university ID
     * @return the generated OTP token entity
     */
    OtpToken generateOtp(String email, String universityId);

    /**
     * Verify the provided OTP against the stored hash
     * 
     * @param email the user's email address
     * @param universityId the user's university ID
     * @param otp the OTP to verify
     * @return the OTP token if verification is successful
     * @throws com.Lamicons.AuthAmsService.exception.OtpException if verification fails
     */
    OtpToken verifyOtp(String email, String universityId, String otp);

    /**
     * Log OTP for development/testing (separate microservice handles email sending)
     * 
     * @param email the recipient's email address
     * @param otp the OTP to log
     */
    void sendOtp(String email, String otp);

    /**
     * Clean up expired OTP tokens
     */
    void cleanupExpiredTokens();
}