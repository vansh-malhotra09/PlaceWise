package com.placewise.exception;

/**
 * Exception thrown for authentication and authorization failures
 * such as invalid credentials, expired sessions, and access denied.
 */
public class AuthenticationException extends PlaceWiseException {
    private static final String ERROR_CODE = "PW_AUTH";

    public AuthenticationException(String message) {
        super(message, ERROR_CODE);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
