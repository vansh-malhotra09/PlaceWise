package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents a configurable system setting managed by administrators.
 * Maps to the 'admin_settings' table in the database.
 */
public class AdminSetting {

    private int id;
    private String settingKey;
    private String settingValue;
    private String description;
    private int updatedBy;
    private LocalDateTime updatedAt;

    // ── Constructors ──────────────────────────────────────────────────

    public AdminSetting() {
    }

    public AdminSetting(String settingKey, String settingValue, String description, int updatedBy) {
        this.settingKey = settingKey;
        this.settingValue = settingValue;
        this.description = description;
        this.updatedBy = updatedBy;
        this.updatedAt = LocalDateTime.now();
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSettingKey() {
        return settingKey;
    }

    public void setSettingKey(String settingKey) {
        this.settingKey = settingKey;
    }

    public String getSettingValue() {
        return settingValue;
    }

    public void setSettingValue(String settingValue) {
        this.settingValue = settingValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(int updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "AdminSetting{id=" + id +
                ", settingKey='" + settingKey + '\'' +
                ", settingValue='" + settingValue + '\'' +
                '}';
    }
}
