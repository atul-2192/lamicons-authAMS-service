package com.Lamicons.AuthAmsService.exception;

import org.springframework.http.HttpStatus;

/**
 * Exception thrown for OTP-related errors.
 * Returns HTTP 400 status code.
 */
public class OtpException extends ApiException {

    public OtpException(String message) {
        super(message, HttpStatus.BAD_REQUEST, "OTP_ERROR");
    }

    public OtpException(String message, Throwable cause) {
        super(message, cause, HttpStatus.BAD_REQUEST, "OTP_ERROR");
    }

    /**
     * Exception for expired OTP
     */
    public static class OtpExpiredException extends OtpException {
        public OtpExpiredException() {
            super("OTP has expired. Please request a new one.");
        }
    }

    /**
     * Exception for invalid OTP
     */
    public static class InvalidOtpException extends OtpException {
        public InvalidOtpException() {
            super("Invalid OTP provided.");
        }
    }

    /**
     * Exception for already verified OTP
     */
    public static class OtpAlreadyVerifiedException extends OtpException {
        public OtpAlreadyVerifiedException() {
            super("OTP has already been verified.");
        }
    }
}