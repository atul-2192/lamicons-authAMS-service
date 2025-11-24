package com.Lamicons.AuthAmsService.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

/**
 * Response DTO for OTP generation.
 * Contains OTP generation confirmation.
 */
public record OtpResponse(
        boolean success,
        String message,
        String email,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime expiresAt,
        
        int validityMinutes
) {}