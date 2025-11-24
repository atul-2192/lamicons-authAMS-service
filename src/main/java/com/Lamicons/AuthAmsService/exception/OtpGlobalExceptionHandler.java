package com.Lamicons.AuthAmsService.exception;

import com.Lamicons.AuthAmsService.dto.response.OtpApiResponse;
import com.Lamicons.AuthAmsService.exception.otp.OtpExpiredException;
import com.Lamicons.AuthAmsService.exception.otp.OtpInvalidException;
import com.Lamicons.AuthAmsService.exception.otp.RateLimitExceededException;
import com.Lamicons.AuthAmsService.exception.otp.TooManyOtpAttemptsException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for OTP authentication module.
 * Handles OTP-specific exceptions and validation errors with structured JSON responses.
 */
@Slf4j
@RestControllerAdvice(basePackages = "com.Lamicons.AuthAmsService.controller")
public class OtpGlobalExceptionHandler {
    
    /**
     * Handle OTP expired exception
     */
    @ExceptionHandler(OtpExpiredException.class)
    public ResponseEntity<OtpApiResponse<String>> handleOtpExpired(OtpExpiredException ex) {
        log.warn("OtpGlobalExceptionHandler :: handleOtpExpired() :: OTP expired for email: {}", ex.getEmail());
        
        OtpApiResponse<String> response = OtpApiResponse.error(
            "OTP has expired. Please request a new OTP.",
            ex.getEmail()
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    /**
     * Handle OTP invalid exception
     */
    @ExceptionHandler(OtpInvalidException.class)
    public ResponseEntity<OtpApiResponse<String>> handleOtpInvalid(OtpInvalidException ex) {
        log.warn("OtpGlobalExceptionHandler :: handleOtpInvalid() :: Invalid OTP for email: {}, remaining attempts: {}", 
                ex.getEmail(), ex.getRemainingAttempts());
        
        String message = String.format("Invalid OTP. %d attempts remaining.", ex.getRemainingAttempts());
        
        OtpApiResponse<String> response = OtpApiResponse.error(message, ex.getEmail());
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    /**
     * Handle too many OTP attempts exception
     */
    @ExceptionHandler(TooManyOtpAttemptsException.class)
    public ResponseEntity<OtpApiResponse<String>> handleTooManyAttempts(TooManyOtpAttemptsException ex) {
        log.warn("OtpGlobalExceptionHandler :: handleTooManyAttempts() :: Too many OTP attempts for email: {}, max attempts: {}", 
                ex.getEmail(), ex.getMaxAttempts());
        
        String message = String.format("Too many failed OTP attempts. Please try again after %d minutes.", 
                ex.getBlockTimeMinutes());
        
        OtpApiResponse<String> response = OtpApiResponse.error(message, ex.getEmail());
        
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }
    
    /**
     * Handle rate limit exceeded exception
     */
    @ExceptionHandler(RateLimitExceededException.class)
    public ResponseEntity<OtpApiResponse<String>> handleRateLimitExceeded(RateLimitExceededException ex) {
        log.warn("OtpGlobalExceptionHandler :: handleRateLimitExceeded() :: Rate limit exceeded for email: {}, max requests: {}", 
                ex.getEmail(), ex.getMaxRequests());
        
        String message = String.format("Rate limit exceeded. You can request OTP again after %d minutes.", 
                ex.getResetTimeMinutes());
        
        OtpApiResponse<String> response = OtpApiResponse.error(message, ex.getEmail());
        
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
    }
    
    /**
     * Handle validation errors from @Valid annotations
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<OtpApiResponse<Map<String, String>>> handleValidationErrors(MethodArgumentNotValidException ex) {
        log.warn("OtpGlobalExceptionHandler :: handleValidationErrors() :: Validation failed: {}", ex.getMessage());
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        OtpApiResponse<Map<String, String>> response = OtpApiResponse.error(
            "Validation failed",
            errors,
            null
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Handle authentication exceptions
     */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<OtpApiResponse<String>> handleAuthenticationError(AuthenticationException ex) {
        log.error("OtpGlobalExceptionHandler :: handleAuthenticationError() :: Authentication error: {}", ex.getMessage());
        
        OtpApiResponse<String> response = OtpApiResponse.error(
            "Authentication failed: " + ex.getMessage(),
            null
        );
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    /**
     * Handle general runtime exceptions
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<OtpApiResponse<String>> handleRuntimeException(RuntimeException ex) {
        log.error("OtpGlobalExceptionHandler :: handleRuntimeException() :: Runtime error: {}", ex.getMessage(), ex);
        
        // Don't expose internal error details to client
        OtpApiResponse<String> response = OtpApiResponse.error(
            "An internal error occurred. Please try again later.",
            null
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * Handle general exceptions
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<OtpApiResponse<String>> handleGeneralException(Exception ex) {
        log.error("OtpGlobalExceptionHandler :: handleGeneralException() :: Unexpected error: {}", ex.getMessage(), ex);
        
        // Don't expose internal error details to client
        OtpApiResponse<String> response = OtpApiResponse.error(
            "An unexpected error occurred. Please contact support if the issue persists.",
            null
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
    
    /**
     * Handle illegal argument exceptions
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<OtpApiResponse<String>> handleIllegalArgument(IllegalArgumentException ex) {
        log.warn("OtpGlobalExceptionHandler :: handleIllegalArgument() :: Invalid argument: {}", ex.getMessage());
        
        OtpApiResponse<String> response = OtpApiResponse.error(
            "Invalid request: " + ex.getMessage(),
            null
        );
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
    
    /**
     * Handle null pointer exceptions
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<OtpApiResponse<String>> handleNullPointer(NullPointerException ex) {
        log.error("OtpGlobalExceptionHandler :: handleNullPointer() :: Null pointer error: {}", ex.getMessage(), ex);
        
        OtpApiResponse<String> response = OtpApiResponse.error(
            "A system error occurred. Please try again.",
            null
        );
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}