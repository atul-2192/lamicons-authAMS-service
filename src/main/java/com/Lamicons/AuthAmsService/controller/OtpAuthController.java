package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.request.SendOtpRequest;
import com.Lamicons.AuthAmsService.dto.request.VerifyOtpRequest;
import com.Lamicons.AuthAmsService.dto.response.JwtResponse;
import com.Lamicons.AuthAmsService.dto.response.OtpApiResponse;
import com.Lamicons.AuthAmsService.entity.Profile;
import com.Lamicons.AuthAmsService.entity.Role;
import com.Lamicons.AuthAmsService.entity.User;
import com.Lamicons.AuthAmsService.service.EmailService;
import com.Lamicons.AuthAmsService.service.JwtAuthService;
import com.Lamicons.AuthAmsService.service.OtpAuthService;
import com.Lamicons.AuthAmsService.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * REST controller for OTP-based authentication operations.
 * Handles OTP generation, verification, and JWT token creation.
 * 
 * Endpoints:
 * POST /auth/send-otp - Send OTP to user's email
 * POST /auth/verify-otp - Verify OTP and generate JWT tokens
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class OtpAuthController {
    
    private final OtpAuthService otpAuthService;
    private final UserService userService;
    private final JwtAuthService jwtAuthService;
    private final EmailService emailService;
    
    /**
     * Send OTP to user's email for authentication
     * 
     * @param request the send OTP request containing email and user details
     * @return OTP API response indicating success or failure
     */
    @PostMapping("/send-otp")
    public ResponseEntity<OtpApiResponse<String>> sendOtp(@Valid @RequestBody SendOtpRequest request) {
        log.info("OtpAuthController :: sendOtp() :: Received OTP request for email: {}", request.email());
        
        try {
            // Extract request data
            String email = request.normalizedEmail();
            String name = request.name();
            String universityId = request.universityId();
            Role role = request.role();
            
            // Generate OTP
            String otp = otpAuthService.generateOtp(email);
            log.info("OtpAuthController :: sendOtp() :: OTP generated successfully for email: {}", email);
            
            // Send OTP via email
            emailService.sendOtpEmail(email, name, otp);
            log.info("OtpAuthController :: sendOtp() :: OTP sent successfully to email: {}", email);
            
            // Create success response
            OtpApiResponse<String> response = OtpApiResponse.success(
                "OTP sent successfully to " + email,
                email
            );
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("OtpAuthController :: sendOtp() :: Failed to send OTP for email: {} - Error: {}", 
                     request.email(), e.getMessage(), e);
            
            OtpApiResponse<String> response = OtpApiResponse.error(
                "Failed to send OTP: " + e.getMessage(),
                request.normalizedEmail()
            );
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Verify OTP and authenticate user
     * 
     * @param request the verify OTP request containing email and OTP
     * @return JWT response with access tokens and user information
     */
    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        log.info("OtpAuthController :: verifyOtp() :: Received OTP verification for email: {}", request.email());
        
        try {
            // Extract request data
            String email = request.normalizedEmail();
            String otp = request.normalizedOtp();
            String name = request.name();
            String universityId = request.universityId();
            Role role = request.role();
            
            // Verify OTP
            boolean isValidOtp = otpAuthService.verifyOtp(email, otp);
            if (!isValidOtp) {
                log.warn("OtpAuthController :: verifyOtp() :: Invalid OTP provided for email: {}", email);
                
                OtpApiResponse<String> response = OtpApiResponse.error(
                    "Invalid or expired OTP",
                    email
                );
                
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            log.info("OtpAuthController :: verifyOtp() :: OTP verified successfully for email: {}", email);
            
            // Find or create user
            Optional<User> existingUser = userService.findByEmail(email);
            User user;
            Profile profile;
            
            if (existingUser.isPresent()) {
                // Existing user
                user = existingUser.get();
                profile = userService.getActiveProfile(user);
                
                if (profile == null) {
                    log.error("OtpAuthController :: verifyOtp() :: No active profile found for existing user: {}", email);
                    
                    OtpApiResponse<String> response = OtpApiResponse.error(
                        "User account configuration error. Please contact support.",
                        email
                    );
                    
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
                
                // Update last login
                userService.updateLastLogin(user);
                
                log.info("OtpAuthController :: verifyOtp() :: Existing user authenticated: {}", email);
                
            } else {
                // New user - create account with profile
                user = userService.createUserWithProfile(email, name, universityId, role);
                profile = userService.getActiveProfile(user);
                
                if (profile == null) {
                    log.error("OtpAuthController :: verifyOtp() :: Failed to create profile for new user: {}", email);
                    
                    OtpApiResponse<String> response = OtpApiResponse.error(
                        "Failed to create user account. Please try again.",
                        email
                    );
                    
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
                
                // Send welcome email
                emailService.sendWelcomeEmail(email, name);
                
                log.info("OtpAuthController :: verifyOtp() :: New user created and authenticated: {}", email);
            }
            
            // Generate JWT tokens
            JwtResponse jwtResponse = jwtAuthService.generateTokenResponse(user, profile);
            log.info("OtpAuthController :: verifyOtp() :: JWT tokens generated for user: {}", email);
            
            // Invalidate OTP after successful verification
            otpAuthService.invalidateOtp(email);
            
            return ResponseEntity.ok(jwtResponse);
            
        } catch (Exception e) {
            log.error("OtpAuthController :: verifyOtp() :: OTP verification failed for email: {} - Error: {}", 
                     request.email(), e.getMessage(), e);
            
            OtpApiResponse<String> response = OtpApiResponse.error(
                "OTP verification failed: " + e.getMessage(),
                request.normalizedEmail()
            );
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Refresh JWT access token using refresh token
     * 
     * @param refreshToken the refresh token
     * @return new JWT response with updated access token
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@RequestParam("refreshToken") String refreshToken) {
        log.info("OtpAuthController :: refreshToken() :: Received token refresh request");
        
        try {
            // Extract username from refresh token
            String email = jwtAuthService.validateAccessToken(refreshToken);
            if (email == null) {
                log.warn("OtpAuthController :: refreshToken() :: Invalid refresh token");
                
                OtpApiResponse<String> response = OtpApiResponse.error(
                    "Invalid refresh token",
                    null
                );
                
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // Find user and profile
            Optional<User> userOpt = userService.findByEmail(email);
            if (userOpt.isEmpty()) {
                log.warn("OtpAuthController :: refreshToken() :: User not found for email: {}", email);
                
                OtpApiResponse<String> response = OtpApiResponse.error(
                    "User not found",
                    email
                );
                
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
            
            User user = userOpt.get();
            Profile profile = userService.getActiveProfile(user);
            
            if (profile == null) {
                log.warn("OtpAuthController :: refreshToken() :: No active profile found for user: {}", email);
                
                OtpApiResponse<String> response = OtpApiResponse.error(
                    "No active profile found",
                    email
                );
                
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }
            
            // Generate new tokens
            JwtResponse jwtResponse = jwtAuthService.refreshToken(refreshToken, user, profile);
            log.info("OtpAuthController :: refreshToken() :: Tokens refreshed successfully for user: {}", email);
            
            return ResponseEntity.ok(jwtResponse);
            
        } catch (Exception e) {
            log.error("OtpAuthController :: refreshToken() :: Token refresh failed - Error: {}", 
                     e.getMessage(), e);
            
            OtpApiResponse<String> response = OtpApiResponse.error(
                "Token refresh failed: " + e.getMessage(),
                null
            );
            
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    /**
     * Health check endpoint for OTP authentication service
     * 
     * @return simple status message
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("OTP Authentication Service is running");
    }
}