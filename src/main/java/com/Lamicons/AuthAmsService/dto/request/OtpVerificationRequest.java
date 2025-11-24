package com.Lamicons.AuthAmsService.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for OTP verification.
 * Used for verifying OTP during student authentication.
 */
public record OtpVerificationRequest(
        @NotBlank(message = "Email or University ID is required")
        @Size(max = 100, message = "Email or University ID should not exceed 100 characters")
        String emailOrUniversityId,
        
        @NotBlank(message = "OTP is required")
        @Pattern(regexp = "\\d{6}", message = "OTP must be 6 digits")
        String otp
) {}