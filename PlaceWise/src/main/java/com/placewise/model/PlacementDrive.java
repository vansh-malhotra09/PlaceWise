package com.placewise.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a placement drive with eligibility criteria and requirements.
 */
public class PlacementDrive {
    private int id;
    private int companyId;
    private String jobRole;
    private String jobDescription;
    private double packageLpa;
    private String jobLocation;
    private double minCgpa;
    private int maxBacklogs;
    private String eligibleBranches;
    private int graduationYear;
    private int atsMinScore;
    private LocalDateTime applicationDeadline;
    private int maxPositions;
    private LocalDateTime driveDate;
    private boolean active;
    private DriveStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient fields (populated by JOINs / extra queries)
    private String companyName;
    private List<String> requiredSkills;
    private List<String> requiredKeywords;

    public PlacementDrive() {
        this.active = true;
        this.status = DriveStatus.UPCOMING;
        this.minCgpa = 0.0;
        this.maxBacklogs = 0;
        this.atsMinScore = 70;
        this.requiredSkills = new ArrayList<>();
        this.requiredKeywords = new ArrayList<>();
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCompanyId() { return companyId; }
    public void setCompanyId(int companyId) { this.companyId = companyId; }

    public String getJobRole() { return jobRole; }
    public void setJobRole(String jobRole) { this.jobRole = jobRole; }

    public String getJobDescription() { return jobDescription; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }

    public double getPackageLpa() { return packageLpa; }
    public void setPackageLpa(double packageLpa) { this.packageLpa = packageLpa; }

    public String getJobLocation() { return jobLocation; }
    public void setJobLocation(String jobLocation) { this.jobLocation = jobLocation; }

    public double getMinCgpa() { return minCgpa; }
    public void setMinCgpa(double minCgpa) { this.minCgpa = minCgpa; }

    public int getMaxBacklogs() { return maxBacklogs; }
    public void setMaxBacklogs(int maxBacklogs) { this.maxBacklogs = maxBacklogs; }

    public String getEligibleBranches() { return eligibleBranches; }
    public void setEligibleBranches(String eligibleBranches) { this.eligibleBranches = eligibleBranches; }

    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }

    public int getAtsMinScore() { return atsMinScore; }
    public void setAtsMinScore(int atsMinScore) { this.atsMinScore = atsMinScore; }

    public LocalDateTime getApplicationDeadline() { return applicationDeadline; }
    public void setApplicationDeadline(LocalDateTime applicationDeadline) { this.applicationDeadline = applicationDeadline; }

    public int getMaxPositions() { return maxPositions; }
    public void setMaxPositions(int maxPositions) { this.maxPositions = maxPositions; }

    public LocalDateTime getDriveDate() { return driveDate; }
    public void setDriveDate(LocalDateTime driveDate) { this.driveDate = driveDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public DriveStatus getStatus() { return status; }
    public void setStatus(DriveStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public List<String> getRequiredSkills() { return requiredSkills; }
    public void setRequiredSkills(List<String> requiredSkills) { this.requiredSkills = requiredSkills; }

    public List<String> getRequiredKeywords() { return requiredKeywords; }
    public void setRequiredKeywords(List<String> requiredKeywords) { this.requiredKeywords = requiredKeywords; }

    @Override
    public String toString() {
        return "PlacementDrive{id=" + id + ", jobRole='" + jobRole + "', company='" + companyName +
               "', package=" + packageLpa + " LPA, status=" + status + '}';
    }
}
