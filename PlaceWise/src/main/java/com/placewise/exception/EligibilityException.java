package com.placewise.exception;

/**
 * Exception thrown for eligibility check errors
 * such as missing criteria data, rule evaluation failures, and criteria conflicts.
 */
public class EligibilityException extends PlaceWiseException {
    private static final String ERROR_CODE = "PW_ELIGIBILITY";

    public EligibilityException(String message) {
        super(message, ERROR_CODE);
    }

    public EligibilityException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
