package com.Lamicons.AuthAmsService.dto.request;

import com.Lamicons.AuthAmsService.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for verifying OTP and authenticating user.
 * Uses Java record for immutability and clean code.
 */
public record VerifyOtpRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,
    
    @NotBlank(message = "OTP is required")
    @Pattern(regexp = "^[0-9]{6}$", message = "OTP must be 6 digits")
    String otp,
    
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name should not exceed 100 characters")
    String name,
    
    @Size(max = 50, message = "University ID should not exceed 50 characters")
    String universityId,
    
    @NotNull(message = "Role is required")
    Role role
) {
    /**
     * Factory method for creating VerifyOtpRequest
     */
    public static VerifyOtpRequest of(String email, String otp, String name, String universityId, Role role) {
        return new VerifyOtpRequest(email, otp, name, universityId, role);
    }
    
    /**
     * Get normalized email (lowercase, trimmed)
     */
    public String normalizedEmail() {
        return email != null ? email.trim().toLowerCase() : null;
    }
    
    /**
     * Get normalized OTP (trimmed)
     */
    public String normalizedOtp() {
        return otp != null ? otp.trim() : null;
    }
}