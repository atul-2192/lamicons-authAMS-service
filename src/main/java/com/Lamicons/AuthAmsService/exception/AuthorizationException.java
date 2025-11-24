package com.Lamicons.AuthAmsService.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for authorization-related errors.
 * Returns HTTP 403 status code.
 */
public class AuthorizationException extends ApiException {

    public AuthorizationException(String message) {
        super(message, HttpStatus.FORBIDDEN, "ACCESS_DENIED");
    }

    public AuthorizationException(String message, Throwable cause) {
        super(message, cause, HttpStatus.FORBIDDEN, "ACCESS_DENIED");
    }
}