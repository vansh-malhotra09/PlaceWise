package com.placewise.exception;

/**
 * Exception thrown for resume parsing and processing errors
 * such as unsupported file formats, corrupted files, and extraction failures.
 */
public class ResumeProcessingException extends PlaceWiseException {
    private static final String ERROR_CODE = "PW_RESUME";

    public ResumeProcessingException(String message) {
        super(message, ERROR_CODE);
    }

    public ResumeProcessingException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
