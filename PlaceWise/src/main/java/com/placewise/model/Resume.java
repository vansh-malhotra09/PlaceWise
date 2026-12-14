package com.placewise.model;

import java.time.LocalDateTime;

/**
 * Represents an uploaded student resume.
 * Maps to the 'resumes' table in the database.
 */
public class Resume {

    private int id;
    private int studentId;
    private String fileName;
    private String filePath;
    private FileType fileType;
    private long fileSize;
    private String extractedText;
    private int version;
    private boolean current;
    private LocalDateTime uploadedAt;

    /**
     * Supported resume file types.
     */
    public enum FileType {
        PDF, DOCX
    }

    // ── Constructors ──────────────────────────────────────────────────

    public Resume() {
    }

    public Resume(int studentId, String fileName, String filePath, FileType fileType, long fileSize) {
        this.studentId = studentId;
        this.fileName = fileName;
        this.filePath = filePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.version = 1;
        this.current = true;
        this.uploadedAt = LocalDateTime.now();
    }

    public Resume(int studentId, String fileName, String filePath, FileType fileType, long fileSize, String extractedText, int version) {
        this(studentId, fileName, filePath, fileType, fileSize);
        this.extractedText = extractedText;
        this.version = version;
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

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public FileType getFileType() {
        return fileType;
    }

    public void setFileType(FileType fileType) {
        this.fileType = fileType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getExtractedText() {
        return extractedText;
    }

    public void setExtractedText(String extractedText) {
        this.extractedText = extractedText;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public boolean isCurrent() {
        return current;
    }

    public void setCurrent(boolean current) {
        this.current = current;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    // ── Object Overrides ──────────────────────────────────────────────

    @Override
    public String toString() {
        return "Resume{id=" + id +
                ", studentId=" + studentId +
                ", fileName='" + fileName + '\'' +
                ", fileType=" + fileType +
                ", version=" + version +
                ", current=" + current +
                '}';
    }
}
