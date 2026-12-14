package com.placewise.model;

/**
 * Represents a single category breakdown of an ATS score.
 * Maps to the 'ats_score_breakdowns' table in the database.
 */
public class ATSScoreBreakdown {

    private int id;
    private int atsResultId;
    private String category;
    private double maxScore;
    private double achievedScore;
    private String details;

    // ── Constructors ──────────────────────────────────────────────────

    public ATSScoreBreakdown() {
    }

    public ATSScoreBreakdown(int atsResultId, String category, double maxScore, double achievedScore, String details) {
        this.atsResultId = atsResultId;
        this.category = category;
        this.maxScore = maxScore;
        this.achievedScore = achievedScore;
        this.details = details;
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAtsResultId() {
        return atsResultId;
    }

    public void setAtsResultId(int atsResultId) {
        this.atsResultId = atsResultId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getMaxScore() {
        return maxScore;
    }

    public void setMaxScore(double maxScore) {
        this.maxScore = maxScore;
    }

    public double getAchievedScore() {
        return achievedScore;
    }

    public void setAchievedScore(double achievedScore) {
        this.achievedScore = achievedScore;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "ATSScoreBreakdown{id=" + id +
                ", atsResultId=" + atsResultId +
                ", category='" + category + '\'' +
                ", maxScore=" + maxScore +
                ", achievedScore=" + achievedScore +
                '}';
    }
}
