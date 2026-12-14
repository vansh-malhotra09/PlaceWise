package com.placewise.exception;

/**
 * Exception thrown for ATS (Applicant Tracking System) analysis errors
 * such as scoring failures, keyword extraction issues, and analysis timeouts.
 */
public class ATSAnalysisException extends PlaceWiseException {
    private static final String ERROR_CODE = "PW_ATS";

    public ATSAnalysisException(String message) {
        super(message, ERROR_CODE);
    }

    public ATSAnalysisException(String message, Throwable cause) {
        super(message, ERROR_CODE, cause);
    }
}
