package com.Lamicons.AuthAmsService.dto.response;

import com.Lamicons.AuthAmsService.entity.Role;

import java.util.UUID;

/**
 * JWT response containing authentication tokens and user information.
 * Uses Java record for immutability and type safety.
 */
public record JwtResponse(
    UUID userId,
    UUID profileId,
    String name,
    String email,
    Role role,
    String accessToken,
    String refreshToken,
    long expiresIn // seconds
) {
    /**
     * Factory method for creating JwtResponse
     */
    public static JwtResponse of(UUID userId, UUID profileId, String name, String email, 
                                Role role, String accessToken, String refreshToken, long expiresIn) {
        return new JwtResponse(userId, profileId, name, email, role, accessToken, refreshToken, expiresIn);
    }
    
    /**
     * Create response with access token only (for refresh scenarios)
     */
    public static JwtResponse withAccessTokenOnly(UUID userId, UUID profileId, String name, 
                                                 String email, Role role, String accessToken, long expiresIn) {
        return new JwtResponse(userId, profileId, name, email, role, accessToken, null, expiresIn);
    }
}