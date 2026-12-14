package com.placewise.exception;

/**
 * Exception thrown for input validation failures.
 * Includes the field name that failed validation.
 */
public class ValidationException extends PlaceWiseException {
    private static final String ERROR_CODE = "PW_VALIDATION";
    private final String fieldName;

    public ValidationException(String message) {
        super(message, ERROR_CODE);
        this.fieldName = "unknown";
    }

    public ValidationException(String fieldName, String message) {
        super(message, ERROR_CODE);
        this.fieldName = fieldName;
    }

    public ValidationException(String fieldName, String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
