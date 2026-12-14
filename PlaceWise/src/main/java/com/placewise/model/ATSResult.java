package com.placewise.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents the result of an ATS (Applicant Tracking System) analysis
 * of a student's resume against a placement drive's requirements.
 * Maps to the 'ats_results' table in the database.
 */
public class ATSResult {

    private int id;
    private int studentId;
    private int resumeId;
    private int driveId;
    private int overallScore;
    private double skillsScore;
    private double keywordsScore;
    private double projectsScore;
    private double educationScore;
    private double certificationsScore;
    private double completenessScore;
    private List<String> matchedKeywords;
    private List<String> missingKeywords;
    private List<String> detectedSkills;
    private boolean eligible;
    private int borderlineUsed;
    private String eligibilityReasons;
    private LocalDateTime analyzedAt;

    // Transient display fields – populated by JOINs, not stored in ats_results
    private String studentName;
    private String companyName;
    private String jobRole;

    // ── Constructors ──────────────────────────────────────────────────

    public ATSResult() {
        this.matchedKeywords = new ArrayList<>();
        this.missingKeywords = new ArrayList<>();
        this.detectedSkills = new ArrayList<>();
    }

    public ATSResult(int studentId, int resumeId, int driveId, int overallScore) {
        this.studentId = studentId;
        this.resumeId = resumeId;
        this.driveId = driveId;
        this.overallScore = overallScore;
        this.matchedKeywords = new ArrayList<>();
        this.missingKeywords = new ArrayList<>();
        this.detectedSkills = new ArrayList<>();
        this.analyzedAt = LocalDateTime.now();
    }

    // ── List ↔ CSV Serialization ──────────────────────────────────────

    /**
     * Serializes a list of strings into a single comma-separated string
     * for database storage.
     *
     * @param list the list to serialize
     * @return a comma-separated string, or empty string if list is null/empty
     */
    public static String serializeList(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        return String.join(",", list);
    }

    /**
     * Deserializes a comma-separated string back into a list of
     * trimmed, non-blank strings.
     *
     * @param csv the comma-separated string
     * @return a mutable list of strings
     */
    public static List<String> deserializeList(String csv) {
        if (csv == null || csv.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toList());
    }

    // Convenience instance methods

    public String getMatchedKeywordsCsv() {
        return serializeList(matchedKeywords);
    }

    public void setMatchedKeywordsFromCsv(String csv) {
        this.matchedKeywords = deserializeList(csv);
    }

    public String getMissingKeywordsCsv() {
        return serializeList(missingKeywords);
    }

    public void setMissingKeywordsFromCsv(String csv) {
        this.missingKeywords = deserializeList(csv);
    }

    public String getDetectedSkillsCsv() {
        return serializeList(detectedSkills);
    }

    public void setDetectedSkillsFromCsv(String csv) {
        this.detectedSkills = deserializeList(csv);
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getResumeId() {
        return resumeId;
    }

    public void setResumeId(int resumeId) {
        this.resumeId = resumeId;
    }

    public int getDriveId() {
        return driveId;
    }

    public void setDriveId(int driveId) {
        this.driveId = driveId;
    }

    public int getOverallScore() {
        return overallScore;
    }

    public void setOverallScore(int overallScore) {
        this.overallScore = overallScore;
    }

    public double getSkillsScore() {
        return skillsScore;
    }

    public void setSkillsScore(double skillsScore) {
        this.skillsScore = skillsScore;
    }

    public double getKeywordsScore() {
        return keywordsScore;
    }

    public void setKeywordsScore(double keywordsScore) {
        this.keywordsScore = keywordsScore;
    }

    public double getProjectsScore() {
        return projectsScore;
    }

    public void setProjectsScore(double projectsScore) {
        this.projectsScore = projectsScore;
    }

    public double getEducationScore() {
        return educationScore;
    }

    public void setEducationScore(double educationScore) {
        this.educationScore = educationScore;
    }

    public double getCertificationsScore() {
        return certificationsScore;
    }

    public void setCertificationsScore(double certificationsScore) {
        this.certificationsScore = certificationsScore;
    }

    public double getCompletenessScore() {
        return completenessScore;
    }

    public void setCompletenessScore(double completenessScore) {
        this.completenessScore = completenessScore;
    }

    public List<String> getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(List<String> matchedKeywords) {
        this.matchedKeywords = matchedKeywords != null ? matchedKeywords : new ArrayList<>();
    }

    public List<String> getMissingKeywords() {
        return missingKeywords;
    }

    public void setMissingKeywords(List<String> missingKeywords) {
        this.missingKeywords = missingKeywords != null ? missingKeywords : new ArrayList<>();
    }

    public List<String> getDetectedSkills() {
        return detectedSkills;
    }

    public void setDetectedSkills(List<String> detectedSkills) {
        this.detectedSkills = detectedSkills != null ? detectedSkills : new ArrayList<>();
    }

    public boolean isEligible() {
        return eligible;
    }

    public void setEligible(boolean eligible) {
        this.eligible = eligible;
    }

    public int getBorderlineUsed() {
        return borderlineUsed;
    }

    public void setBorderlineUsed(int borderlineUsed) {
        this.borderlineUsed = borderlineUsed;
    }

    public String getEligibilityReasons() {
        return eligibilityReasons;
    }

    public void setEligibilityReasons(String eligibilityReasons) {
        this.eligibilityReasons = eligibilityReasons;
    }

    public LocalDateTime getAnalyzedAt() {
        return analyzedAt;
    }

    public void setAnalyzedAt(LocalDateTime analyzedAt) {
        this.analyzedAt = analyzedAt;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJobRole() {
        return jobRole;
    }

    public void setJobRole(String jobRole) {
        this.jobRole = jobRole;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "ATSResult{id=" + id +
                ", studentId=" + studentId +
                ", driveId=" + driveId +
                ", overallScore=" + overallScore +
                ", eligible=" + eligible +
                ", analyzedAt=" + analyzedAt +
                '}';
    }
}
