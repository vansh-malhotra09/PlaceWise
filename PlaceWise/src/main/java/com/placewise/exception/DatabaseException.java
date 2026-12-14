package com.placewise.exception;

/**
 * Custom unchecked exception for database-related errors.
 * Wraps SQLExceptions and other database failures with meaningful messages.
 */
public class DatabaseException extends RuntimeException {

    public DatabaseException(String message) {
        super(message);
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
