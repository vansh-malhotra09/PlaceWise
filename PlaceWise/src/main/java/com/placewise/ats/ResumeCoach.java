package com.placewise.ats;

import com.placewise.model.ATSResult;
import com.placewise.model.PlacementDrive;
import com.placewise.model.ResumeSuggestion;
import com.placewise.resume.ResumeTextNormalizer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * PlaceWise Resume Coach.
 * Analyzes resume deficits and provides targeted, ethical improvement recommendations.
 */
public class ResumeCoach {

    /**
     * Generates tailored improvement suggestions across 5 categories:
     * Skills, Projects, Education, Certifications, and Formatting.
     */
    public List<ResumeSuggestion> generateSuggestions(String resumeText, PlacementDrive drive, ATSResult atsResult, int studentId) {
        List<ResumeSuggestion> suggestions = new ArrayList<>();
        if (resumeText == null || atsResult == null) return suggestions;

        String normalized = ResumeTextNormalizer.normalize(resumeText);
        Map<String, String> sections = ResumeTextNormalizer.detectSections(resumeText);

        // 1. Technical Skills Recommendations
        List<String> missing = atsResult.getMissingKeywords();
        if (missing != null && !missing.isEmpty()) {
            int showCount = Math.min(6, missing.size());
            String sample = String.join(", ", missing.subList(0, showCount));
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.SKILLS,
                    "Incorporate missing core skills required by " + (drive != null ? drive.getJobRole() : "this role") +
                            ": [" + sample + (missing.size() > showCount ? "..." : "") +
                            "]. Ensure you only list skills you genuinely understand.",
                    ResumeSuggestion.Priority.HIGH
            ));
        }

        if (atsResult.getSkillsScore() < 60.0) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.SKILLS,
                    "Group your skills into structured categories such as 'Languages', 'Frameworks', 'Databases', and 'Developer Tools'.",
                    ResumeSuggestion.Priority.MEDIUM
            ));
        }

        // 2. Projects Recommendations
        String projText = sections.getOrDefault("projects", sections.getOrDefault("academic projects", ""));
        if (projText.isEmpty()) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.PROJECTS,
                    "Add a dedicated 'Projects' section featuring 2-3 substantial technical projects that showcase end-to-end development.",
                    ResumeSuggestion.Priority.HIGH
            ));
        } else {
            if (!projText.matches(".*\\d+%.*") && !projText.matches(".*\\d+\\+?.*")) {
                suggestions.add(new ResumeSuggestion(
                        atsResult.getId(), studentId,
                        ResumeSuggestion.SuggestionCategory.PROJECTS,
                        "Quantify your project outcomes using metrics (e.g., 'Achieved 95% test coverage', 'Reduced query latency by 35%').",
                        ResumeSuggestion.Priority.MEDIUM
                ));
            }
            if (!normalized.contains("github") && !normalized.contains("gitlab")) {
                suggestions.add(new ResumeSuggestion(
                        atsResult.getId(), studentId,
                        ResumeSuggestion.SuggestionCategory.PROJECTS,
                        "Include hyperlinks to live demos or GitHub source code repositories for your key projects.",
                        ResumeSuggestion.Priority.LOW
                ));
            }
        }

        // 3. Education Recommendations
        if (!sections.containsKey("education")) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.EDUCATION,
                    "Ensure you have a prominent 'Education' section stating degree (e.g., B.Tech in CSE), university, graduation year, and CGPA.",
                    ResumeSuggestion.Priority.HIGH
            ));
        } else {
            if (!normalized.contains("cgpa") && !normalized.contains("gpa")) {
                suggestions.add(new ResumeSuggestion(
                        atsResult.getId(), studentId,
                        ResumeSuggestion.SuggestionCategory.EDUCATION,
                        "Explicitly state your cumulative CGPA or percentage in the education section for automated ATS filtering.",
                        ResumeSuggestion.Priority.MEDIUM
                ));
            }
        }

        // 4. Certifications Recommendations
        if (atsResult.getCertificationsScore() < 30.0) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.CERTIFICATIONS,
                    "Add recognized industry certifications (e.g., Oracle Certified Java Associate, AWS Cloud Practitioner, Coursera/NPTEL credentials).",
                    ResumeSuggestion.Priority.MEDIUM
            ));
        }

        // 5. Formatting Recommendations
        int wordCount = resumeText.split("\\s+").length;
        if (wordCount < 200) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.FORMATTING,
                    "Your resume is unusually brief (" + wordCount + " words). Expand on responsibilities, project architectures, and methodologies.",
                    ResumeSuggestion.Priority.HIGH
            ));
        } else if (wordCount > 1200) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.FORMATTING,
                    "Resume length exceeds 1200 words. Condense descriptions into clear, active bullet points to keep it under 2 pages.",
                    ResumeSuggestion.Priority.LOW
            ));
        }

        if (!normalized.contains("@") || !normalized.matches(".*\\d{10}.*")) {
            suggestions.add(new ResumeSuggestion(
                    atsResult.getId(), studentId,
                    ResumeSuggestion.SuggestionCategory.FORMATTING,
                    "Verify your contact header contains a valid university email, contact phone number, and city/state location.",
                    ResumeSuggestion.Priority.HIGH
            ));
        }

        return suggestions;
    }
}
