package com.placewise.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

/**
 * Utility class for date and time formatting, parsing, and calculations.
 */
public final class DateUtil {

    // Common date format patterns
    public static final String PATTERN_DISPLAY = "dd MMM yyyy";
    public static final String PATTERN_DISPLAY_TIME = "dd MMM yyyy, hh:mm a";
    public static final String PATTERN_ISO_DATE = "yyyy-MM-dd";
    public static final String PATTERN_ISO_DATETIME = "yyyy-MM-dd HH:mm:ss";
    public static final String PATTERN_SHORT = "dd/MM/yyyy";
    public static final String PATTERN_FULL = "EEEE, dd MMMM yyyy";

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern(PATTERN_DISPLAY);
    private static final DateTimeFormatter DISPLAY_TIME_FORMATTER =
            DateTimeFormatter.ofPattern(PATTERN_DISPLAY_TIME);
    private static final DateTimeFormatter ISO_DATE_FORMATTER =
            DateTimeFormatter.ofPattern(PATTERN_ISO_DATE);
    private static final DateTimeFormatter ISO_DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern(PATTERN_ISO_DATETIME);

    private DateUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Formats a LocalDateTime to a display string (e.g., "15 Nov 2026").
     *
     * @param dateTime the date/time to format
     * @return formatted string or empty string if null
     */
    public static String formatDisplay(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DISPLAY_FORMATTER);
    }

    /**
     * Formats a LocalDateTime with time (e.g., "15 Nov 2026, 02:30 PM").
     *
     * @param dateTime the date/time to format
     * @return formatted string or empty string if null
     */
    public static String formatDisplayWithTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(DISPLAY_TIME_FORMATTER);
    }

    /**
     * Formats a LocalDateTime to ISO date (e.g., "2026-11-15").
     *
     * @param dateTime the date/time to format
     * @return formatted string or empty string if null
     */
    public static String formatISO(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(ISO_DATE_FORMATTER);
    }

    /**
     * Formats a LocalDateTime to ISO date-time (e.g., "2026-11-15 14:30:00").
     *
     * @param dateTime the date/time to format
     * @return formatted string or empty string if null
     */
    public static String formatISODateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";
        return dateTime.format(ISO_DATETIME_FORMATTER);
    }

    /**
     * Formats a LocalDateTime with a custom pattern.
     *
     * @param dateTime the date/time to format
     * @param pattern  the format pattern
     * @return formatted string or empty string if null
     */
    public static String format(LocalDateTime dateTime, String pattern) {
        if (dateTime == null || pattern == null) return "";
        return dateTime.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * Formats a LocalDate to a display string (e.g., "15 Nov 2026").
     *
     * @param date the date to format
     * @return formatted string or empty string if null
     */
    public static String formatDisplay(LocalDate date) {
        if (date == null) return "";
        return date.format(DISPLAY_FORMATTER);
    }

    /**
     * Parses a string to LocalDateTime using ISO date-time pattern.
     *
     * @param dateStr the date string to parse
     * @return parsed LocalDateTime or null if parsing fails
     */
    public static LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDateTime.parse(dateStr.trim(), ISO_DATETIME_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Parses a string to LocalDateTime using a custom pattern.
     *
     * @param dateStr the date string to parse
     * @param pattern the format pattern
     * @return parsed LocalDateTime or null if parsing fails
     */
    public static LocalDateTime parseDateTime(String dateStr, String pattern) {
        if (dateStr == null || dateStr.isBlank() || pattern == null) return null;
        try {
            return LocalDateTime.parse(dateStr.trim(), DateTimeFormatter.ofPattern(pattern));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Parses a string to LocalDate using ISO date pattern.
     *
     * @param dateStr the date string to parse
     * @return parsed LocalDate or null if parsing fails
     */
    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.isBlank()) return null;
        try {
            return LocalDate.parse(dateStr.trim(), ISO_DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * Calculates the number of days until a deadline from now.
     *
     * @param deadline the deadline date/time
     * @return days until deadline (negative if passed)
     */
    public static long daysUntilDeadline(LocalDateTime deadline) {
        if (deadline == null) return 0;
        return ChronoUnit.DAYS.between(LocalDateTime.now(), deadline);
    }

    /**
     * Calculates the number of days until a deadline date from today.
     *
     * @param deadline the deadline date
     * @return days until deadline (negative if passed)
     */
    public static long daysUntilDeadline(LocalDate deadline) {
        if (deadline == null) return 0;
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    /**
     * Checks whether a deadline has passed.
     *
     * @param deadline the deadline date/time
     * @return true if the deadline is before the current time
     */
    public static boolean isDeadlinePassed(LocalDateTime deadline) {
        if (deadline == null) return true;
        return deadline.isBefore(LocalDateTime.now());
    }

    /**
     * Checks whether a deadline date has passed.
     *
     * @param deadline the deadline date
     * @return true if the deadline is before today
     */
    public static boolean isDeadlinePassed(LocalDate deadline) {
        if (deadline == null) return true;
        return deadline.isBefore(LocalDate.now());
    }

    /**
     * Formats a relative time string (e.g., "2 days ago", "just now", "in 3 hours").
     *
     * @param dateTime the date/time to format relative to now
     * @return human-readable relative time string
     */
    public static String formatRelativeTime(LocalDateTime dateTime) {
        if (dateTime == null) return "";

        LocalDateTime now = LocalDateTime.now();
        boolean isPast = dateTime.isBefore(now);
        LocalDateTime earlier = isPast ? dateTime : now;
        LocalDateTime later = isPast ? now : dateTime;

        long minutes = ChronoUnit.MINUTES.between(earlier, later);
        long hours = ChronoUnit.HOURS.between(earlier, later);
        long days = ChronoUnit.DAYS.between(earlier, later);
        long weeks = days / 7;
        long months = ChronoUnit.MONTHS.between(earlier, later);

        String timeStr;
        if (minutes < 1) {
            timeStr = "just now";
            return timeStr;
        } else if (minutes < 60) {
            timeStr = minutes + (minutes == 1 ? " minute" : " minutes");
        } else if (hours < 24) {
            timeStr = hours + (hours == 1 ? " hour" : " hours");
        } else if (days < 7) {
            timeStr = days + (days == 1 ? " day" : " days");
        } else if (weeks < 4) {
            timeStr = weeks + (weeks == 1 ? " week" : " weeks");
        } else {
            timeStr = months + (months == 1 ? " month" : " months");
        }

        return isPast ? timeStr + " ago" : "in " + timeStr;
    }
}
