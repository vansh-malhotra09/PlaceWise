package com.placewise.resume;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Text preprocessing, tokenization, normalization, and section segmentation for ATS resume parsing.
 */
public class ResumeTextNormalizer {

    private static final Pattern SPECIAL_CHARS = Pattern.compile("[^a-zA-Z0-9\\s+#./\\-]");
    private static final Pattern MULTIPLE_SPACES = Pattern.compile("\\s+");

    /**
     * Normalizes text by converting to lowercase, cleaning non-alphanumeric punctuation
     * (preserving +, #, ., / for C++, C#, Node.js, CI/CD), and collapsing whitespace.
     */
    public static String normalize(String text) {
        if (text == null) return "";
        String normalized = text.toLowerCase().trim();
        normalized = SPECIAL_CHARS.matcher(normalized).replaceAll(" ");
        normalized = MULTIPLE_SPACES.matcher(normalized).replaceAll(" ");
        return normalized.trim();
    }

    /**
     * Extracts unique words from text.
     */
    public static Set<String> extractUniqueWords(String text) {
        if (text == null || text.trim().isEmpty()) return Collections.emptySet();
        return Arrays.stream(normalize(text).split("\\s+"))
                .filter(w -> w.length() > 1)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    /**
     * Extracts n-grams for multi-word keyword phrases (e.g., "machine learning", "spring boot").
     */
    public static Set<String> extractNGrams(String text, int n) {
        Set<String> ngrams = new LinkedHashSet<>();
        String[] words = normalize(text).split("\\s+");
        if (words.length < n) return ngrams;

        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                if (j > 0) sb.append(" ");
                sb.append(words[i + j]);
            }
            ngrams.add(sb.toString());
        }
        return ngrams;
    }

    /**
     * Extracts all n-grams from 1 to maxN.
     */
    public static Set<String> extractAllNGrams(String text, int maxN) {
        Set<String> allNGrams = new LinkedHashSet<>();
        for (int n = 1; n <= maxN; n++) {
            allNGrams.addAll(extractNGrams(text, n));
        }
        return allNGrams;
    }

    /**
     * Determines whether text contains a specific keyword or phrase safely.
     */
    public static boolean containsKeyword(String text, String keyword) {
        if (text == null || keyword == null || keyword.trim().isEmpty()) return false;
        String normalizedText = " " + normalize(text) + " ";
        String normalizedKeyword = " " + normalize(keyword) + " ";
        return normalizedText.contains(normalizedKeyword);
    }

    /**
     * Segments a resume into recognized section blocks (education, skills, projects, etc.).
     */
    public static Map<String, String> detectSections(String text) {
        Map<String, String> sections = new LinkedHashMap<>();
        if (text == null || text.trim().isEmpty()) return sections;

        String[] headers = {
                "experience", "work experience", "education", "projects", "academic projects",
                "technical skills", "skills", "certifications", "achievements", "summary",
                "profile", "objective", "contact", "publications", "leadership"
        };

        String lower = text.toLowerCase();
        List<int[]> found = new ArrayList<>();

        for (String h : headers) {
            int idx = 0;
            while ((idx = lower.indexOf(h, idx)) != -1) {
                // Ensure header is at line start or preceded by newline
                boolean isStart = (idx == 0 || text.charAt(idx - 1) == '\n' || text.charAt(idx - 1) == '\r');
                if (isStart) {
                    found.add(new int[]{idx, h.length(), h.hashCode()});
                    break;
                }
                idx += h.length();
            }
        }

        found.sort(Comparator.comparingInt(a -> a[0]));

        for (int i = 0; i < found.size(); i++) {
            int start = found.get(i)[0];
            int headerLen = found.get(i)[1];
            int end = (i + 1 < found.size()) ? found.get(i + 1)[0] : text.length();

            String headerName = lower.substring(start, start + headerLen).trim();
            String content = text.substring(start + headerLen, end).trim();
            sections.put(headerName, content);
        }

        return sections;
    }
}
