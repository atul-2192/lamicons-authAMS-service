package com.Lamicons.AuthAmsService.dto.response;

import java.time.LocalDateTime;

/**
 * Modern API response wrapper using Java record for OTP module.
 * Provides consistent response structure with immutability.
 */
public record OtpApiResponse<T>(
    boolean success,
    String message,
    T data,
    String path,
    LocalDateTime timestamp
) {
    /**
     * Factory method for successful responses
     */
    public static <T> OtpApiResponse<T> success(T data, String message, String path) {
        return new OtpApiResponse<>(true, message, data, path, LocalDateTime.now());
    }
    
    /**
     * Factory method for successful responses with default message
     */
    public static <T> OtpApiResponse<T> success(T data, String path) {
        return success(data, "Operation completed successfully", path);
    }
    
    /**
     * Factory method for error responses
     */
    public static <T> OtpApiResponse<T> error(String message, String path) {
        return new OtpApiResponse<>(false, message, null, path, LocalDateTime.now());
    }
    
    /**
     * Factory method for error responses with data
     */
    public static <T> OtpApiResponse<T> error(String message, T errorData, String path) {
        return new OtpApiResponse<>(false, message, errorData, path, LocalDateTime.now());
    }
}