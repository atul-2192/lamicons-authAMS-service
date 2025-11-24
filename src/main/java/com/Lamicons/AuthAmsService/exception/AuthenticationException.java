package com.Lamicons.AuthAmsService.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for authentication-related errors.
 * Returns HTTP 401 status code.
 */
public class AuthenticationException extends ApiException {

    public AuthenticationException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED");
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause, HttpStatus.UNAUTHORIZED, "AUTHENTICATION_FAILED");
    }
}