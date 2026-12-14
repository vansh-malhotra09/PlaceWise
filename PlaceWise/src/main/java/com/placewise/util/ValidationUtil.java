package com.placewise.util;

import com.placewise.exception.ValidationException;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * Utility class for centralized input validation across UI and service layers.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^\\+?[0-9]{10,15}$"
    );

    private static final Pattern URL_PATTERN = Pattern.compile(
            "^(https?://)?[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}(/.*)?$"
    );

    private static final Pattern LETTER_PATTERN = Pattern.compile("[a-zA-Z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");

    private ValidationUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Validates an email address format.
     *
     * @param email the email address to validate
     * @return true if the email format is valid
     */
    public static boolean isValidEmail(String email) {
        if (isNullOrBlank(email)) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Checks password strength: minimum 8 characters, at least one letter and one digit.
     *
     * @param password the password to check
     * @return true if the password meets policy requirements
     */
    public static boolean isStrongPassword(String password) {
        if (isNullOrBlank(password) || password.length() < 8) {
            return false;
        }
        return LETTER_PATTERN.matcher(password).find()
                && DIGIT_PATTERN.matcher(password).find();
    }

    /**
     * Returns a human-readable description of password requirements.
     *
     * @return password requirement description
     */
    public static String getPasswordRequirements() {
        return "Password must be at least 8 characters and include at least one letter and one digit.";
    }

    /**
     * Validates a website URL or domain string.
     *
     * @param url the website URL to validate
     * @return true if valid
     */
    public static boolean isValidUrl(String url) {
        if (isNullOrBlank(url)) {
            return false;
        }
        return URL_PATTERN.matcher(url.trim()).matches();
    }

    /**
     * Validates a phone number (10-15 digits, optional leading +).
     *
     * @param phone the phone number to validate
     * @return true if the phone format is valid
     */
    public static boolean isValidPhone(String phone) {
        if (isNullOrBlank(phone)) {
            return false;
        }
        return PHONE_PATTERN.matcher(phone.trim().replaceAll("[\\s-]", "")).matches();
    }

    /**
     * Validates a CGPA value (must be between 0.0 and 10.0 inclusive).
     *
     * @param cgpa the CGPA value to validate
     * @return true if the CGPA is within valid range
     */
    public static boolean isValidCGPA(double cgpa) {
        return cgpa >= 0.0 && cgpa <= 10.0;
    }

    /**
     * Validates a CGPA string and checks range.
     *
     * @param cgpaStr the CGPA string to validate
     * @return true if parseable and within 0-10
     */
    public static boolean isValidCGPA(String cgpaStr) {
        if (isNullOrBlank(cgpaStr)) {
            return false;
        }
        try {
            double cgpa = Double.parseDouble(cgpaStr.trim());
            return isValidCGPA(cgpa);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks that a string is not null, not empty, and not blank.
     *
     * @param value the string to check
     * @return true if the string has content
     */
    public static boolean isNonEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Checks if a string is null or blank.
     *
     * @param value the string to check
     * @return true if null or blank
     */
    public static boolean isNullOrBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * Validates a file extension against allowed resume extensions (.pdf, .docx).
     *
     * @param fileName the file name to check
     * @return true if the extension is allowed
     */
    public static boolean isValidFileExtension(String fileName) {
        return isValidFileExtension(fileName, Constants.ALLOWED_RESUME_EXTENSIONS);
    }

    /**
     * Validates a file extension against a list of allowed extensions.
     *
     * @param fileName           the file name to check
     * @param allowedExtensions  array of allowed extensions (e.g., ".pdf", ".docx")
     * @return true if the extension is in the allowed list
     */
    public static boolean isValidFileExtension(String fileName, String[] allowedExtensions) {
        if (isNullOrBlank(fileName)) {
            return false;
        }
        String lower = fileName.toLowerCase().trim();
        return Arrays.stream(allowedExtensions)
                .anyMatch(lower::endsWith);
    }

    /**
     * Validates file size against the maximum allowed size (10 MB).
     *
     * @param fileSizeBytes the file size in bytes
     * @return true if the file size is within limits
     */
    public static boolean isValidFileSize(long fileSizeBytes) {
        return fileSizeBytes > 0 && fileSizeBytes <= Constants.MAX_FILE_SIZE_BYTES;
    }

    /**
     * Validates file size against a custom maximum.
     *
     * @param fileSizeBytes the file size in bytes
     * @param maxSizeBytes  the maximum allowed size in bytes
     * @return true if the file size is within limits
     */
    public static boolean isValidFileSize(long fileSizeBytes, long maxSizeBytes) {
        return fileSizeBytes > 0 && fileSizeBytes <= maxSizeBytes;
    }

    public static boolean isNotEmpty(String value) {
        return isNonEmpty(value);
    }

    public static boolean isValidPassword(String password) {
        return isStrongPassword(password);
    }

    public static boolean isValidCgpa(double cgpa) {
        return isValidCGPA(cgpa);
    }

    public static boolean isValidResumeExtension(String fileName) {
        return isValidFileExtension(fileName);
    }

    public static boolean isValidFileSize(java.io.File file) {
        return file != null && isValidFileSize(file.length());
    }

    public static boolean isValidAtsScore(int score) {
        return score >= 0 && score <= 100;
    }

    public static void requireNonBlank(String value, String fieldName, String message) {
        if (isNullOrBlank(value)) {
            throw new ValidationException(message, fieldName);
        }
    }

    public static void requireRange(double value, double min, double max, String fieldName, String message) {
        if (Double.isNaN(value) || value < min || value > max) {
            throw new ValidationException(message, fieldName);
        }
    }

    public static void requireRange(int value, int min, int max, String fieldName, String message) {
        if (value < min || value > max) {
            throw new ValidationException(message, fieldName);
        }
    }
}
