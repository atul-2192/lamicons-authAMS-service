package com.Lamicons.AuthAmsService.controller;

import com.Lamicons.AuthAmsService.dto.APIResponse;
import com.Lamicons.AuthAmsService.dto.request.CreateAdminRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.CreateStaffAccountRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.OtpRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.OtpVerificationRequestDTO;
import com.Lamicons.AuthAmsService.dto.request.RefreshTokenRequestDTO;
import com.Lamicons.AuthAmsService.dto.response.AuthResponseDTO;
import com.Lamicons.AuthAmsService.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for authentication operations.
 * Handles OTP generation, verification, and token management.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Authentication and authorization endpoints")
public class AuthController {

    private final AuthService authService;

    /**
     * Create admin account for system setup
     */
    @PostMapping("/create-admin")
    @Operation(
        summary = "Create admin account",
        description = "Create an admin account for system management. This endpoint should be used during initial setup."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Admin account created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or email already exists"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<APIResponse<AuthResponseDTO>> createAdmin(
            @Valid @RequestBody CreateAdminRequestDTO request,
            HttpServletRequest httpRequest) {
        
        log.info("Admin creation request received for email: {}", request.getEmail());
        
        AuthResponseDTO authResponse = authService.createAdminAccount(request);
        
        APIResponse<AuthResponseDTO> response = APIResponse.success(
                authResponse,
                "Admin account created successfully",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Create staff account (instructor or coordinator) - Admin only
     */
    @PostMapping("/create-staff")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(
        summary = "Create staff account",
        description = "Create an instructor or coordinator account. This endpoint can only be accessed by administrators."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Staff account created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or email already exists"),
        @ApiResponse(responseCode = "403", description = "Access denied - Admin role required"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<APIResponse<AuthResponseDTO>> createStaffAccount(
            @Valid @RequestBody CreateStaffAccountRequestDTO request,
            HttpServletRequest httpRequest) {
        
        log.info("Staff account creation request received for email: {} with role: {}", 
                request.getEmail(), request.getRole());
        
        AuthResponseDTO authResponse = authService.createStaffAccount(request);
        
        APIResponse<AuthResponseDTO> response = APIResponse.success(
                authResponse,
                "Staff account created successfully",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Request OTP for authentication
     */
    @PostMapping("/request-otp")
    @Operation(
        summary = "Request OTP for authentication",
        description = "Generate and send OTP to the provided email for authentication. " +
                     "The university ID and email must match an existing student record."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "OTP sent successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request data or student not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<APIResponse<String>> requestOtp(
            @Valid @RequestBody OtpRequestDTO request,
            HttpServletRequest httpRequest) {
        
        log.info("OTP request received for email: {} and universityId: {}", 
                request.getEmail(), request.getUniversityId());
        
        authService.requestOtp(request);
        
        APIResponse<String> response = APIResponse.success(
                "OTP has been sent to your email address",
                "OTP sent successfully",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Verify OTP and get authentication tokens
     */
    @PostMapping("/verify-otp")
    @Operation(
        summary = "Verify OTP and authenticate",
        description = "Verify the provided OTP and return JWT access and refresh tokens. " +
                     "Creates a new user account if this is the first login."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentication successful"),
        @ApiResponse(responseCode = "400", description = "Invalid OTP or request data"),
        @ApiResponse(responseCode = "401", description = "Authentication failed"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<APIResponse<AuthResponseDTO>> verifyOtp(
            @Valid @RequestBody OtpVerificationRequestDTO request,
            HttpServletRequest httpRequest) {
        
        log.info("OTP verification request received for email: {} and universityId: {}", 
                request.getEmail(), request.getUniversityId());
        
        AuthResponseDTO authResponse = authService.verifyOtp(request);
        
        APIResponse<AuthResponseDTO> response = APIResponse.success(
                authResponse,
                "Authentication successful",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Refresh access token using refresh token
     */
    @PostMapping("/refresh")
    @Operation(
        summary = "Refresh access token",
        description = "Exchange a valid refresh token for a new access token and refresh token. " +
                     "The old refresh token will be invalidated."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token refreshed successfully"),
        @ApiResponse(responseCode = "401", description = "Invalid or expired refresh token"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<APIResponse<AuthResponseDTO>> refreshToken(
            @Valid @RequestBody RefreshTokenRequestDTO request,
            HttpServletRequest httpRequest) {
        
        log.info("Token refresh request received");
        
        AuthResponseDTO authResponse = authService.refreshToken(request);
        
        APIResponse<AuthResponseDTO> response = APIResponse.success(
                authResponse,
                "Token refreshed successfully",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Revoke all tokens for a user (logout from all devices)
     */
    @PostMapping("/revoke-all")
    @Operation(
        summary = "Revoke all tokens for a user",
        description = "Revoke all refresh tokens for the specified user, effectively logging them out from all devices."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "All tokens revoked successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request"),
        @ApiResponse(responseCode = "404", description = "User not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<APIResponse<String>> revokeAllTokens(
            @RequestParam String email,
            HttpServletRequest httpRequest) {
        
        log.info("Revoke all tokens request received for email: {}", email);
        
        authService.revokeAllTokens(email);
        
        APIResponse<String> response = APIResponse.success(
                "All tokens have been revoked",
                "Tokens revoked successfully",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(
        summary = "Authentication service health check",
        description = "Check if the authentication service is running properly."
    )
    public ResponseEntity<APIResponse<String>> healthCheck(HttpServletRequest httpRequest) {
        
        APIResponse<String> response = APIResponse.success(
                "Authentication service is running",
                "Service is healthy",
                httpRequest.getRequestURI()
        );
        
        return ResponseEntity.ok(response);
    }
}