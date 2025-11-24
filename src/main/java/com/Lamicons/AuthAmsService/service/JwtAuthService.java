package com.Lamicons.AuthAmsService.service;

import com.Lamicons.AuthAmsService.dto.response.JwtResponse;
import com.Lamicons.AuthAmsService.entity.Profile;
import com.Lamicons.AuthAmsService.entity.Role;
import com.Lamicons.AuthAmsService.entity.User;
import com.Lamicons.AuthAmsService.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

/**
 * JWT service for OTP authentication module.
 * Handles JWT token generation and validation for authenticated users.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JwtAuthService {
    
    private final JwtUtil jwtUtil;
    
    /**
     * Generate JWT response for authenticated user
     * 
     * @param user the authenticated user
     * @param profile the user's active profile
     * @return JWT response with tokens and user info
     */
    public JwtResponse generateTokenResponse(User user, Profile profile) {
        log.info("JwtAuthService :: generateTokenResponse() :: Generating tokens for user: {}, profile: {}", 
                user.getEmail(), profile.getId());
        
        try {
            // Prepare roles - convert single profile role to Set
            Set<Role> roles = Set.of(profile.getRole());
            
            // Generate access token using existing JwtUtil
            String accessToken = jwtUtil.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getUniversityId(),
                profile.getName(),
                roles,
                profile.getId() // Using profile ID as student ID for now
            );
            
            // Generate refresh token
            String refreshToken = jwtUtil.generateRefreshToken(user.getId(), user.getEmail());
            
            // Get token expiry
            long expiresIn = jwtUtil.getAccessTokenExpirySeconds();
            
            JwtResponse response = JwtResponse.of(
                user.getId(),
                profile.getId(),
                profile.getName(),
                user.getEmail(),
                profile.getRole(),
                accessToken,
                refreshToken,
                expiresIn
            );
            
            log.info("JwtAuthService :: generateTokenResponse() :: Tokens generated successfully for user: {}", 
                    user.getEmail());
            
            return response;
            
        } catch (Exception e) {
            log.error("JwtAuthService :: generateTokenResponse() :: Failed to generate tokens for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            throw new RuntimeException("Failed to generate JWT tokens", e);
        }
    }
    
    /**
     * Refresh access token using refresh token
     * 
     * @param refreshToken the valid refresh token
     * @param user the user object
     * @param profile the user's profile
     * @return new JWT response with updated access token
     */
    public JwtResponse refreshToken(String refreshToken, User user, Profile profile) {
        log.info("JwtAuthService :: refreshToken() :: Refreshing token for user: {}", user.getEmail());
        
        try {
            // Validate refresh token
            if (!jwtUtil.validateRefreshToken(refreshToken)) {
                throw new RuntimeException("Invalid refresh token");
            }
            
            // Prepare roles - convert single profile role to Set
            Set<Role> roles = Set.of(profile.getRole());
            
            // Generate new access token
            String newAccessToken = jwtUtil.generateAccessToken(
                user.getId(),
                user.getEmail(),
                user.getUniversityId(),
                profile.getName(),
                roles,
                profile.getId() // Using profile ID as student ID for now
            );
            
            // Get token expiry
            long expiresIn = jwtUtil.getAccessTokenExpirySeconds();
            
            JwtResponse response = JwtResponse.withAccessTokenOnly(
                user.getId(),
                profile.getId(),
                profile.getName(),
                user.getEmail(),
                profile.getRole(),
                newAccessToken,
                expiresIn
            );
            
            log.info("JwtAuthService :: refreshToken() :: Token refreshed successfully for user: {}", 
                    user.getEmail());
            
            return response;
            
        } catch (Exception e) {
            log.error("JwtAuthService :: refreshToken() :: Failed to refresh token for user: {} - Error: {}", 
                     user.getEmail(), e.getMessage(), e);
            throw new RuntimeException("Failed to refresh JWT token", e);
        }
    }
    
    /**
     * Validate access token and extract user email
     * 
     * @param accessToken the access token to validate
     * @return user email if token is valid
     */
    public String validateAccessToken(String accessToken) {
        log.debug("JwtAuthService :: validateAccessToken() :: Validating access token");
        
        try {
            if (!jwtUtil.isTokenExpired(accessToken)) {
                String email = jwtUtil.extractUsername(accessToken);
                log.debug("JwtAuthService :: validateAccessToken() :: Token validated for user: {}", email);
                return email;
            }
            
            log.warn("JwtAuthService :: validateAccessToken() :: Token is expired");
            return null;
            
        } catch (Exception e) {
            log.error("JwtAuthService :: validateAccessToken() :: Token validation failed - Error: {}", 
                     e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Validate token for specific user
     * 
     * @param accessToken the access token
     * @param email the expected email
     * @return true if token is valid for user
     */
    public boolean validateTokenForUser(String accessToken, String email) {
        log.debug("JwtAuthService :: validateTokenForUser() :: Validating token for user: {}", email);
        
        try {
            return jwtUtil.validateToken(accessToken, email);
        } catch (Exception e) {
            log.error("JwtAuthService :: validateTokenForUser() :: Token validation failed for user: {} - Error: {}", 
                     email, e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Extract user ID from access token
     * 
     * @param accessToken the access token
     * @return user ID if token is valid
     */
    public UUID getUserIdFromToken(String accessToken) {
        try {
            return jwtUtil.extractUserId(accessToken);
        } catch (Exception e) {
            log.error("JwtAuthService :: getUserIdFromToken() :: Failed to extract user ID - Error: {}", 
                     e.getMessage(), e);
            return null;
        }
    }
    
    /**
     * Extract roles from access token
     * 
     * @param accessToken the access token
     * @return user roles if token is valid
     */
    public Set<Role> getRolesFromToken(String accessToken) {
        try {
            return jwtUtil.extractRoles(accessToken);
        } catch (Exception e) {
            log.error("JwtAuthService :: getRolesFromToken() :: Failed to extract roles - Error: {}", 
                     e.getMessage(), e);
            return Set.of();
        }
    }
    
    /**
     * Get claim value from token
     * 
     * @param token the JWT token
     * @param claimName the claim name
     * @return claim value as string
     */
    public String getClaimFromToken(String token, String claimName) {
        try {
            Object claim = jwtUtil.extractClaim(token, claims -> claims.get(claimName));
            return claim != null ? claim.toString() : null;
        } catch (Exception e) {
            log.error("JwtAuthService :: getClaimFromToken() :: Failed to extract claim '{}' - Error: {}", 
                     claimName, e.getMessage(), e);
            return null;
        }
    }
}