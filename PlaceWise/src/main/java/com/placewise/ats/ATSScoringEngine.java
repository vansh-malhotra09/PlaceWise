package com.placewise.ats;

import com.placewise.model.ATSResult;
import com.placewise.model.ATSScoreBreakdown;
import com.placewise.model.PlacementDrive;
import com.placewise.resume.ResumeTextNormalizer;

import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Intelligent, deterministic ATS Resume Screening Engine.
 * Evaluates candidate resumes against company job requirements across six weighted pillars:
 * 1. Technical Skills Matching (35%)
 * 2. Required Keywords (25%)
 * 3. Relevant Projects (15%)
 * 4. Education Requirements (10%)
 * 5. Certifications (5%)
 * 6. Resume Completeness (10%)
 */
public class ATSScoringEngine {

    private static final Set<String> COMMON_TECH_SKILLS = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    static {
        COMMON_TECH_SKILLS.addAll(Arrays.asList(
                "java", "python", "c", "c++", "c#", "javascript", "typescript", "php", "ruby", "golang", "swift", "kotlin", "rust",
                "spring", "spring boot", "hibernate", "jpa", "django", "flask", "fastapi", "express", "node.js", "react", "angular", "vue.js",
                "html", "css", "html5", "css3", "bootstrap", "tailwind",
                "sql", "mysql", "postgresql", "oracle", "mongodb", "redis", "cassandra", "sqlite",
                "git", "github", "gitlab", "docker", "kubernetes", "jenkins", "aws", "azure", "gcp", "linux", "ci/cd",
                "data structures", "algorithms", "oop", "system design", "microservices", "rest api", "graphql",
                "machine learning", "deep learning", "nlp", "tensorflow", "pytorch", "pandas", "numpy", "scikit-learn",
                "junit", "mockito", "selenium", "postman", "maven", "gradle"
        ));
    }

    private static final Set<String> EDUCATION_TERMS = Set.of(
            "b.tech", "btech", "b.e", "be", "bachelor", "engineering", "m.tech", "mtech",
            "mca", "bca", "computer science", "information technology", "cgpa", "gpa", "percentage",
            "university", "chitkara", "college", "institute", "graduation", "degree"
    );

    private static final Set<String> CERT_TERMS = Set.of(
            "certified", "certification", "certificate", "nptel", "coursera", "udemy",
            "aws certified", "oracle certified", "google cloud", "azure", "hackerank", "leetcode"
    );

    private static final Set<String> PROJECT_TERMS = Set.of(
            "project", "developed", "built", "implemented", "designed", "created", "architected",
            "full stack", "backend", "frontend", "database", "api", "github"
    );

    /**
     * Executes ATS scoring on the given resume against the placement drive.
     */
    public ATSResult analyzeResume(String resumeText, PlacementDrive drive, int studentId, int resumeId, int borderline) {
        ATSResult result = new ATSResult(studentId, resumeId, drive.getId(), 0);
        result.setAnalyzedAt(LocalDateTime.now());
        result.setBorderlineUsed(borderline);
        result.setJobRole(drive.getJobRole());
        result.setCompanyName(drive.getCompanyName());

        if (resumeText == null || resumeText.trim().isEmpty()) {
            result.setOverallScore(0);
            result.setEligible(false);
            result.setEligibilityReasons("Empty or unreadable resume text.");
            return result;
        }

        String normalizedText = ResumeTextNormalizer.normalize(resumeText);
        Set<String> nGrams = ResumeTextNormalizer.extractAllNGrams(resumeText, 3);
        Map<String, String> sections = ResumeTextNormalizer.detectSections(resumeText);

        // 1. Technical Skills Matching (35%)
        List<String> requiredSkills = drive.getRequiredSkills() != null && !drive.getRequiredSkills().isEmpty()
                ? drive.getRequiredSkills()
                : extractSkillsFromText(drive.getJobDescription());

        double skillsScore = calculateSkillsScore(normalizedText, nGrams, requiredSkills);

        // 2. Required Keywords (25%)
        List<String> requiredKeywords = drive.getRequiredKeywords() != null && !drive.getRequiredKeywords().isEmpty()
                ? drive.getRequiredKeywords()
                : extractKeywordsFromText(drive.getJobDescription());

        List<String> matchedKeywords = new ArrayList<>();
        List<String> missingKeywords = new ArrayList<>();
        double keywordsScore = calculateKeywordsScore(normalizedText, nGrams, requiredKeywords, matchedKeywords, missingKeywords);

        // 3. Relevant Projects (15%)
        double projectsScore = calculateProjectsScore(normalizedText, sections, requiredSkills);

        // 4. Education Requirements (10%)
        double educationScore = calculateEducationScore(normalizedText, sections, drive);

        // 5. Certifications (5%)
        double certificationsScore = calculateCertificationsScore(normalizedText, sections);

        // 6. Resume Completeness (10%)
        double completenessScore = calculateCompletenessScore(resumeText, sections);

        // Compute weighted total out of 100
        double totalWeighted = (skillsScore * 0.35)
                + (keywordsScore * 0.25)
                + (projectsScore * 0.15)
                + (educationScore * 0.10)
                + (certificationsScore * 0.05)
                + (completenessScore * 0.10);

        int finalScore = (int) Math.round(Math.max(0.0, Math.min(100.0, totalWeighted)));

        // Detect all technical skills present in resume
        List<String> detectedSkills = COMMON_TECH_SKILLS.stream()
                .filter(s -> ResumeTextNormalizer.containsKeyword(normalizedText, s))
                .sorted()
                .collect(Collectors.toList());

        result.setOverallScore(finalScore);
        result.setSkillsScore(Math.round(skillsScore * 100.0) / 100.0);
        result.setKeywordsScore(Math.round(keywordsScore * 100.0) / 100.0);
        result.setProjectsScore(Math.round(projectsScore * 100.0) / 100.0);
        result.setEducationScore(Math.round(educationScore * 100.0) / 100.0);
        result.setCertificationsScore(Math.round(certificationsScore * 100.0) / 100.0);
        result.setCompletenessScore(Math.round(completenessScore * 100.0) / 100.0);

        result.setMatchedKeywords(matchedKeywords);
        result.setMissingKeywords(missingKeywords);
        result.setDetectedSkills(detectedSkills);

        // Check ATS threshold
        boolean passedAts = finalScore >= borderline;
        result.setEligible(passedAts);
        if (passedAts) {
            result.setEligibilityReasons("ATS Score (" + finalScore + "/100) satisfies or exceeds required borderline (" + borderline + "/100).");
        } else {
            result.setEligibilityReasons("ATS Score (" + finalScore + "/100) is below required borderline (" + borderline + "/100).");
        }

        return result;
    }

    private double calculateSkillsScore(String normalizedText, Set<String> nGrams, List<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) return 75.0; // Base baseline if none specified
        long matched = requiredSkills.stream()
                .filter(s -> ResumeTextNormalizer.containsKeyword(normalizedText, s) || nGrams.contains(s.toLowerCase()))
                .count();
        return ((double) matched / requiredSkills.size()) * 100.0;
    }

    private double calculateKeywordsScore(String normalizedText, Set<String> nGrams, List<String> requiredKeywords,
                                          List<String> matchedOut, List<String> missingOut) {
        if (requiredKeywords == null || requiredKeywords.isEmpty()) {
            return 80.0;
        }

        for (String kw : requiredKeywords) {
            if (ResumeTextNormalizer.containsKeyword(normalizedText, kw) || nGrams.contains(kw.toLowerCase())) {
                matchedOut.add(kw);
            } else {
                missingOut.add(kw);
            }
        }

        return ((double) matchedOut.size() / requiredKeywords.size()) * 100.0;
    }

    private double calculateProjectsScore(String normalizedText, Map<String, String> sections, List<String> requiredSkills) {
        double score = 20.0; // Baseline
        String projContent = sections.getOrDefault("projects", sections.getOrDefault("academic projects", ""));

        if (!projContent.isEmpty()) {
            score += 30.0; // Has distinct projects section
        }

        // Count project action verbs
        long actionWordCount = PROJECT_TERMS.stream()
                .filter(term -> ResumeTextNormalizer.containsKeyword(normalizedText, term))
                .count();
        score += Math.min(25.0, actionWordCount * 5.0);

        // Tech stack alignment in projects
        if (requiredSkills != null && !requiredSkills.isEmpty()) {
            String checkText = projContent.isEmpty() ? normalizedText : projContent;
            long techMatches = requiredSkills.stream()
                    .filter(s -> ResumeTextNormalizer.containsKeyword(checkText, s))
                    .count();
            score += Math.min(25.0, ((double) techMatches / requiredSkills.size()) * 25.0);
        } else {
            score += 15.0;
        }

        return Math.min(100.0, score);
    }

    private double calculateEducationScore(String normalizedText, Map<String, String> sections, PlacementDrive drive) {
        double score = 20.0;
        if (sections.containsKey("education")) {
            score += 30.0;
        }

        long eduMatches = EDUCATION_TERMS.stream()
                .filter(term -> ResumeTextNormalizer.containsKeyword(normalizedText, term))
                .count();
        score += Math.min(30.0, eduMatches * 6.0);

        // Check if degree/branch matches
        if (drive.getEligibleBranches() != null) {
            String[] branches = drive.getEligibleBranches().split(",");
            boolean branchFound = Arrays.stream(branches)
                    .map(String::trim)
                    .anyMatch(b -> ResumeTextNormalizer.containsKeyword(normalizedText, b));
            if (branchFound) score += 20.0;
        } else {
            score += 20.0;
        }

        return Math.min(100.0, score);
    }

    private double calculateCertificationsScore(String normalizedText, Map<String, String> sections) {
        double score = 0.0;
        if (sections.containsKey("certifications")) {
            score += 40.0;
        }

        long certCount = CERT_TERMS.stream()
                .filter(c -> ResumeTextNormalizer.containsKeyword(normalizedText, c))
                .count();
        score += Math.min(60.0, certCount * 20.0);

        return Math.min(100.0, score);
    }

    private double calculateCompletenessScore(String rawText, Map<String, String> sections) {
        double score = 0.0;

        // Word count sanity check (standard 1-2 page resume has 250-900 words)
        int words = rawText.split("\\s+").length;
        if (words >= 250 && words <= 1200) {
            score += 30.0;
        } else if (words >= 150) {
            score += 15.0;
        }

        // Contact information checks
        Pattern emailPattern = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
        if (emailPattern.matcher(rawText).find()) score += 15.0;

        Pattern phonePattern = Pattern.compile("(\\+?\\d{1,3}[- ]?)?\\d{10}");
        if (phonePattern.matcher(rawText).find()) score += 15.0;

        // Section coverage
        if (sections.containsKey("education")) score += 10.0;
        if (sections.containsKey("skills") || sections.containsKey("technical skills")) score += 10.0;
        if (sections.containsKey("projects") || sections.containsKey("academic projects")) score += 10.0;
        if (sections.containsKey("experience") || sections.containsKey("work experience") || sections.containsKey("achievements")) score += 10.0;

        return Math.min(100.0, score);
    }

    private List<String> extractSkillsFromText(String text) {
        if (text == null || text.trim().isEmpty()) return Collections.emptyList();
        String normalized = ResumeTextNormalizer.normalize(text);
        return COMMON_TECH_SKILLS.stream()
                .filter(skill -> ResumeTextNormalizer.containsKeyword(normalized, skill))
                .collect(Collectors.toList());
    }

    private List<String> extractKeywordsFromText(String text) {
        return extractSkillsFromText(text);
    }

    public List<ATSScoreBreakdown> generateBreakdowns(ATSResult result) {
        List<ATSScoreBreakdown> list = new ArrayList<>();
        list.add(new ATSScoreBreakdown(result.getId(), "Technical Skills", 35.0, (result.getSkillsScore() * 0.35),
                "Matched against company's mandatory technical stack."));
        list.add(new ATSScoreBreakdown(result.getId(), "Required Keywords", 25.0, (result.getKeywordsScore() * 0.25),
                "Keywords and domain terminology present in resume."));
        list.add(new ATSScoreBreakdown(result.getId(), "Relevant Projects", 15.0, (result.getProjectsScore() * 0.15),
                "Demonstration of skills through project work and action verbs."));
        list.add(new ATSScoreBreakdown(result.getId(), "Education", 10.0, (result.getEducationScore() * 0.10),
                "Degree, university, branch, and CGPA references."));
        list.add(new ATSScoreBreakdown(result.getId(), "Certifications", 5.0, (result.getCertificationsScore() * 0.05),
                "Relevant professional and online course certifications."));
        list.add(new ATSScoreBreakdown(result.getId(), "Resume Completeness", 10.0, (result.getCompletenessScore() * 0.10),
                "Contact info, word count, structural formatting and section layout."));
        return list;
    }
}
