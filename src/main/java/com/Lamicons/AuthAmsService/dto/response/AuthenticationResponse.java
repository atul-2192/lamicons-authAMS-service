package com.Lamicons.AuthAmsService.dto.response;

import com.Lamicons.AuthAmsService.entity.enums.Role;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response DTO for authentication operations.
 * Contains JWT token and user information.
 */
public record AuthenticationResponse(
        String accessToken,
        String refreshToken,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime accessTokenExpiry,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime refreshTokenExpiry,
        
        UserInfo userInfo
) {
    
    /**
     * Nested record for user information in authentication response.
     */
    public record UserInfo(
            UUID userId,
            UUID profileId,
            String name,
            String email,
            Role role,
            String status
    ) {}
}