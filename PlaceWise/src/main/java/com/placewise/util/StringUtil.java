package com.placewise.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Utility class for common string operations.
 */
public final class StringUtil {

    private static final Pattern SPECIAL_CHARS_PATTERN = Pattern.compile("[^a-zA-Z0-9\\s]");
    private static final Pattern MULTI_WHITESPACE_PATTERN = Pattern.compile("\\s+");
    private static final Pattern WORD_PATTERN = Pattern.compile("\\b[a-zA-Z0-9]+\\b");

    private StringUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Truncates a string to the specified length and appends ellipsis if needed.
     *
     * @param text      the text to truncate
     * @param maxLength the maximum length before truncation
     * @return truncated string with "..." appended, or original if short enough
     */
    public static String truncate(String text, int maxLength) {
        if (text == null) return "";
        if (maxLength <= 3) return text.length() > maxLength ? "..." : text;
        if (text.length() <= maxLength) return text;
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Capitalizes the first letter of a string.
     *
     * @param text the text to capitalize
     * @return text with first letter uppercased
     */
    public static String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return text;
        return Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    /**
     * Joins a list of strings with a comma separator.
     *
     * @param items the list of strings to join
     * @return comma-separated string
     */
    public static String joinWithComma(List<String> items) {
        if (items == null || items.isEmpty()) return "";
        return String.join(", ", items);
    }

    /**
     * Splits a comma-separated string into a list of trimmed strings.
     * Empty entries are filtered out.
     *
     * @param commaSeparated the comma-separated string to split
     * @return list of trimmed, non-empty strings
     */
    public static List<String> splitCommaSeparated(String commaSeparated) {
        if (commaSeparated == null || commaSeparated.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(commaSeparated.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    /**
     * Cleans and normalizes text by converting to lowercase, removing special
     * characters, and collapsing whitespace.
     *
     * @param text the text to normalize
     * @return cleaned text
     */
    public static String cleanAndNormalize(String text) {
        if (text == null) return "";
        String cleaned = text.toLowerCase().trim();
        cleaned = SPECIAL_CHARS_PATTERN.matcher(cleaned).replaceAll(" ");
        cleaned = MULTI_WHITESPACE_PATTERN.matcher(cleaned).replaceAll(" ");
        return cleaned.trim();
    }

    /**
     * Counts the number of occurrences of a word in text (case-insensitive).
     *
     * @param text the text to search in
     * @param word the word to count
     * @return number of occurrences
     */
    public static int countWordOccurrences(String text, String word) {
        if (text == null || word == null || word.isEmpty()) return 0;
        String lowerText = text.toLowerCase();
        String lowerWord = word.toLowerCase();
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(lowerWord) + "\\b");
        Matcher matcher = pattern.matcher(lowerText);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }

    /**
     * Extracts all words from text as a list (alphabetic and numeric tokens).
     *
     * @param text the text to extract words from
     * @return list of words
     */
    public static List<String> extractWords(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }
        List<String> words = new ArrayList<>();
        Matcher matcher = WORD_PATTERN.matcher(text);
        while (matcher.find()) {
            words.add(matcher.group());
        }
        return words;
    }

    /**
     * Checks if a string is null or blank (whitespace-only).
     *
     * @param value the string to check
     * @return true if null or blank
     */
    public static boolean isNullOrBlank(String value) {
        return value == null || value.isBlank();
    }
}
