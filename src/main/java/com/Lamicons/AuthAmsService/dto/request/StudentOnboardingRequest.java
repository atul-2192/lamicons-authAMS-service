package com.Lamicons.AuthAmsService.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * Request DTO for student onboarding by admin.
 * Used for CSV upload and manual student creation.
 */
public record StudentOnboardingRequest(
        @NotNull(message = "University ID is required")
        UUID universityId,
        
        @NotNull(message = "Batch ID is required")
        UUID batchId,
        
        @NotBlank(message = "Student name is required")
        @Size(max = 100, message = "Name should not exceed 100 characters")
        String name,
        
        @NotBlank(message = "University ID is required")
        @Size(max = 50, message = "University ID should not exceed 50 characters")
        String studentUniversityId,
        
        @NotBlank(message = "Email is required")
        @Email(message = "Email should be valid")
        @Size(max = 100, message = "Email should not exceed 100 characters")
        String email
) {}