package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents an in-app notification sent to a user.
 * Maps to the 'notifications' table in the database.
 */
public class Notification {

    private int id;
    private int userId;
    private String title;
    private String message;
    private NotificationType type;
    private boolean read;
    private String relatedEntityType;
    private int relatedEntityId;
    private LocalDateTime createdAt;

    /**
     * Categories of notifications within the PlaceWise system.
     */
    public enum NotificationType {
        INFO, SUCCESS, WARNING, ERROR,
        APPLICATION_UPDATE, DRIVE_ANNOUNCEMENT, ATS_RESULT
    }

    // ── Constructors ──────────────────────────────────────────────────

    public Notification() {
    }

    public Notification(int userId, String title, String message, NotificationType type) {
        this.userId = userId;
        this.title = title;
        this.message = message;
        this.type = type;
        this.read = false;
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters & Setters ─────────────────────────────────────────────

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }

    public String getRelatedEntityType() {
        return relatedEntityType;
    }

    public void setRelatedEntityType(String relatedEntityType) {
        this.relatedEntityType = relatedEntityType;
    }

    public int getRelatedEntityId() {
        return relatedEntityId;
    }

    public void setRelatedEntityId(int relatedEntityId) {
        this.relatedEntityId = relatedEntityId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "Notification{id=" + id +
                ", userId=" + userId +
                ", title='" + title + '\'' +
                ", type=" + type +
                ", read=" + read +
                '}';
    }
}
