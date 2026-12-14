package com.placewise.exception;

/**
 * Base exception for all PlaceWise application errors.
 * Supports error codes for categorizing exceptions.
 */
public class PlaceWiseException extends RuntimeException {
    private final String errorCode;

    public PlaceWiseException(String message) {
        super(message);
        this.errorCode = "PW_GENERAL";
    }

    public PlaceWiseException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public PlaceWiseException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "PW_GENERAL";
    }

    public PlaceWiseException(String message, String errorCode, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }

    public String getErrorCode() {
        return errorCode;
    }
}
