package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents a student profile in the PlaceWise system.
 */
public class Student {
    private int id;
    private int userId;
    private String fullName;
    private String registrationNumber;
    private String phone;
    private String university;
    private String branch;
    private int graduationYear;
    private double cgpa;
    private int activeBacklogs;
    private String technicalSkills;
    private String projects;
    private String certifications;
    private String profilePicturePath;
    private int profileCompletion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Transient fields (not in DB, joined from users table)
    private String email;

    public Student() {
        this.university = "Chitkara University";
        this.profileCompletion = 0;
        this.activeBacklogs = 0;
    }

    /** Creates a defensive copy of an existing Student instance. */
    public Student(Student other) {
        if (other == null) {
            this.university = "Chitkara University";
            return;
        }
        this.id = other.id;
        this.userId = other.userId;
        this.fullName = other.fullName;
        this.registrationNumber = other.registrationNumber;
        this.phone = other.phone;
        this.university = other.university;
        this.branch = other.branch;
        this.graduationYear = other.graduationYear;
        this.cgpa = other.cgpa;
        this.activeBacklogs = other.activeBacklogs;
        this.technicalSkills = other.technicalSkills;
        this.projects = other.projects;
        this.certifications = other.certifications;
        this.profilePicturePath = other.profilePicturePath;
        this.profileCompletion = other.profileCompletion;
        this.createdAt = other.createdAt;
        this.updatedAt = other.updatedAt;
        this.email = other.email;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getUniversity() { return university; }
    public void setUniversity(String university) { this.university = university; }

    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }

    public int getGraduationYear() { return graduationYear; }
    public void setGraduationYear(int graduationYear) { this.graduationYear = graduationYear; }

    public double getCgpa() { return cgpa; }
    public void setCgpa(double cgpa) { this.cgpa = cgpa; }

    public int getActiveBacklogs() { return activeBacklogs; }
    public void setActiveBacklogs(int activeBacklogs) { this.activeBacklogs = activeBacklogs; }

    public String getTechnicalSkills() { return technicalSkills; }
    public void setTechnicalSkills(String technicalSkills) { this.technicalSkills = technicalSkills; }

    public String getProjects() { return projects; }
    public void setProjects(String projects) { this.projects = projects; }

    public String getCertifications() { return certifications; }
    public void setCertifications(String certifications) { this.certifications = certifications; }

    public String getProfilePicturePath() { return profilePicturePath; }
    public void setProfilePicturePath(String profilePicturePath) { this.profilePicturePath = profilePicturePath; }

    public int getProfileCompletion() { return profileCompletion; }
    public void setProfileCompletion(int profileCompletion) { this.profileCompletion = profileCompletion; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    // Convenience aliases
    public String getName() { return fullName; }
    public void setName(String name) { this.fullName = name; }

    public String getDepartment() { return branch; }
    public void setDepartment(String department) { this.branch = department; }

    public String getSkills() { return technicalSkills; }
    public void setSkills(String skills) { this.technicalSkills = skills; }

    public int getBacklogs() { return activeBacklogs; }
    public void setBacklogs(int backlogs) { this.activeBacklogs = backlogs; }

    public String getStatus() { return (activeBacklogs == 0 && cgpa >= 6.0) ? "Eligible" : "Pending"; }

    public int calculateProfileCompletion() {
        int score = 0;
        if (fullName != null && !fullName.trim().isEmpty()) score += 10;
        if (registrationNumber != null && !registrationNumber.trim().isEmpty()) score += 10;
        if (phone != null && !phone.trim().isEmpty()) score += 10;
        if (university != null && !university.trim().isEmpty()) score += 10;
        if (branch != null && !branch.trim().isEmpty()) score += 10;
        if (graduationYear > 2000) score += 10;
        if (cgpa > 0.0) score += 10;
        if (technicalSkills != null && !technicalSkills.trim().isEmpty()) score += 10;
        if (projects != null && !projects.trim().isEmpty()) score += 10;
        if (certifications != null && !certifications.trim().isEmpty()) score += 10;
        this.profileCompletion = score;
        return score;
    }

    @Override
    public String toString() {
        return "Student{id=" + id + ", fullName='" + fullName + "', branch='" + branch +
               "', cgpa=" + cgpa + ", regNo='" + registrationNumber + "'}";
    }
}
