package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents a student's application to a placement drive.
 * Maps to the 'applications' table in the database.
 */
public class Application {

    private int id;
    private int studentId;
    private int driveId;
    private int atsResultId;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private LocalDateTime interviewDate;
    private String remarks;
    private LocalDateTime updatedAt;

    // Transient display fields – populated by JOINs
    private String studentName;
    private String companyName;
    private String jobRole;
    private double packageLpa;
    private int atsScore;

    /**
     * Status lifecycle of a student application.
     */
    public enum ApplicationStatus {
        APPLIED, UNDER_REVIEW, SHORTLISTED, INTERVIEW_SCHEDULED, SELECTED, REJECTED
    }

    // ── Constructors ──────────────────────────────────────────────────

    public Application() {
    }

    public Application(int studentId, int driveId, int atsResultId) {
        this.studentId = studentId;
        this.driveId = driveId;
        this.atsResultId = atsResultId;
        this.status = ApplicationStatus.APPLIED;
        this.appliedAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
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

    public int getDriveId() {
        return driveId;
    }

    public void setDriveId(int driveId) {
        this.driveId = driveId;
    }

    public int getAtsResultId() {
        return atsResultId;
    }

    public void setAtsResultId(int atsResultId) {
        this.atsResultId = atsResultId;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }

    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }

    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }

    public LocalDateTime getInterviewDate() {
        return interviewDate;
    }

    public void setInterviewDate(LocalDateTime interviewDate) {
        this.interviewDate = interviewDate;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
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

    public double getPackageLpa() {
        return packageLpa;
    }

    public void setPackageLpa(double packageLpa) {
        this.packageLpa = packageLpa;
    }

    public int getAtsScore() {
        return atsScore;
    }

    public void setAtsScore(int atsScore) {
        this.atsScore = atsScore;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "Application{id=" + id +
                ", studentId=" + studentId +
                ", driveId=" + driveId +
                ", status=" + status +
                ", appliedAt=" + appliedAt +
                '}';
    }
}
