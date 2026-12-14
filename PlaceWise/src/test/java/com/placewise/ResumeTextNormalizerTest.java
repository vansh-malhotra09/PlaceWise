package com.placewise;

import com.placewise.resume.ResumeTextNormalizer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Resume Text Normalizer & Tokenizer Tests")
public class ResumeTextNormalizerTest {

    @Test
    @DisplayName("Normalizer preserves special programming characters like +, #, ., /")
    void testNormalizePreservesLanguagePunctuation() {
        String input = "Expert in C++, C#, Node.js, and CI/CD pipelines!";
        String normalized = ResumeTextNormalizer.normalize(input);

        assertTrue(normalized.contains("c++"), "Must preserve C++");
        assertTrue(normalized.contains("c#"), "Must preserve C#");
        assertTrue(normalized.contains("node.js"), "Must preserve Node.js");
        assertTrue(normalized.contains("ci/cd"), "Must preserve CI/CD");
    }

    @Test
    @DisplayName("NGram extraction identifies multi-word phrases")
    void testExtractNGrams() {
        String text = "Machine learning and artificial intelligence algorithms";
        Set<String> bigrams = ResumeTextNormalizer.extractNGrams(text, 2);

        assertTrue(bigrams.contains("machine learning"));
        assertTrue(bigrams.contains("artificial intelligence"));
    }

    @Test
    @DisplayName("Section detection segments resume into headers")
    void testDetectSections() {
        String resume = "John Doe\n\nEDUCATION\nB.Tech CSE Chitkara University\n\nPROJECTS\nSmart Placement App\n\nSKILLS\nJava Spring";
        Map<String, String> sections = ResumeTextNormalizer.detectSections(resume);

        assertTrue(sections.containsKey("education"), "Must detect education section");
        assertTrue(sections.containsKey("projects"), "Must detect projects section");
        assertTrue(sections.containsKey("skills"), "Must detect skills section");
    }
}
