package com.Lamicons.AuthAmsService.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for refresh token operations.
 * Used for JWT token refresh.
 */
public record RefreshTokenRequest(
        @NotBlank(message = "Refresh token is required")
        @Size(max = 500, message = "Token should not exceed 500 characters")
        String refreshToken
) {}