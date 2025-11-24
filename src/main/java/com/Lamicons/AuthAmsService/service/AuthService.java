package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.request.CreateAdminRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.CreateStaffAccountRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.OtpRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.OtpVerificationRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.RefreshTokenRequestDTO;
import com.Lamicons.AuthAmsService.dto.response.AuthResponseDTO;

/**
 * Service interface for authentication operations.
 * Handles OTP generation, verification, and token management.
 */
public interface AuthService {

    /**
     * Create admin account for system management
     */
    AuthResponseDTO createAdminAccount(CreateAdminRequestDTO request);

    /**
     * Create staff account (instructor or coordinator) - Admin only
     */
    AuthResponseDTO createStaffAccount(CreateStaffAccountRequestDTO request);

    /**
     * Generate and send OTP for user authentication
     */
    void requestOtp(OtpRequestDTO request);

    /**
     * Verify OTP and return authentication tokens
     */
    AuthResponseDTO verifyOtp(OtpVerificationRequestDTO request);

    /**
     * Refresh access token using refresh token
     */
    AuthResponseDTO refreshToken(RefreshTokenRequestDTO request);

    /**
     * Revoke all refresh tokens for a user
     */
    void revokeAllTokens(String email);

    /**
     * Cleanup expired tokens
     */
    void cleanupExpiredTokens();
}