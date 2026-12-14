package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents a skill in the master skills table.
 */
public class Skill {
    private int id;
    private String name;
    private String category;
    private LocalDateTime createdAt;

    public Skill() {}

    public Skill(String name, String category) {
        this.name = name;
        this.category = category;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "Skill{id=" + id + ", name='" + name + "', category='" + category + "'}";
    }
}
