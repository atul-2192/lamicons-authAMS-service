package com.Lamicons.AuthAmsService.dto.request;

import com.Lamicons.AuthAmsService.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for sending OTP to user's email.
 * Uses Java record for immutability and clean code.
 */
public record SendOtpRequest(
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    String email,
    
    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name should not exceed 100 characters")
    String name,
    
    @Size(max = 50, message = "University ID should not exceed 50 characters")
    String universityId,
    
    @NotNull(message = "Role is required")
    Role role
) {
    /**
     * Factory method for creating SendOtpRequest
     */
    public static SendOtpRequest of(String email, String name, String universityId, Role role) {
        return new SendOtpRequest(email, name, universityId, role);
    }
    
    /**
     * Get normalized email (lowercase, trimmed)
     */
    public String normalizedEmail() {
        return email != null ? email.trim().toLowerCase() : null;
    }
}