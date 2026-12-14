package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents a company participating in placement drives.
 */
public class Company {
    private int id;
    private String name;
    private String industry;
    private String website;
    private String logoPath;
    private String description;
    private String headquarters;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Company() {
        this.active = true;
    }

    public Company(String name, String industry) {
        this();
        this.name = name;
        this.industry = industry;
    }

    public Company(String name, String industry, String website, String headquarters) {
        this(name, industry);
        this.website = website;
        this.headquarters = headquarters;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getLogoPath() { return logoPath; }
    public void setLogoPath(String logoPath) { this.logoPath = logoPath; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getHeadquarters() { return headquarters; }
    public void setHeadquarters(String headquarters) { this.headquarters = headquarters; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Company{id=" + id + ", name='" + name + "', industry='" + industry + "'}";
    }
}
