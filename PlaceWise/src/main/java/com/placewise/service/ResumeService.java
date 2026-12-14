package com.placewise.service;

import com.placewise.config.AppConfig;
import com.placewise.dao.ResumeDAO;
import com.placewise.database.DatabaseConnection;
import com.placewise.exception.ResumeProcessingException;
import com.placewise.exception.ValidationException;
import com.placewise.model.Resume;
import com.placewise.resume.ResumeParser;
import com.placewise.resume.ResumeParserFactory;
import com.placewise.util.FileUtil;
import com.placewise.util.ValidationUtil;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service managing resume uploads, validation, Apache PDFBox/POI text extraction,
 * local storage preservation, and historical version tracking.
 */
public class ResumeService {

    private final ResumeDAO resumeDAO = new ResumeDAO();
    private final MockDataStore mockStore = MockDataStore.getInstance();
    private final String storageDir = AppConfig.get("resume.storage.path", "resumes/");

    public ResumeService() {
        // Ensure storage directory exists
        File dir = new File(storageDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    public Resume uploadAndExtract(File sourceFile, int studentId) throws ResumeProcessingException {
        if (sourceFile == null || !sourceFile.exists()) {
            throw new ValidationException("Selected resume file does not exist.", "file");
        }

        // 1. Extension validation
        String ext = FileUtil.getFileExtension(sourceFile.getName());
        if (!ValidationUtil.isValidResumeExtension(sourceFile.getName())) {
            throw new ValidationException("Invalid format '." + ext + "'. Only .pdf and .docx files are permitted.", "file");
        }

        // 2. File size validation (Max 10 MB)
        if (!ValidationUtil.isValidFileSize(sourceFile)) {
            throw new ValidationException("File size exceeds 10 MB limit (" + FileUtil.getHumanReadableFileSize(sourceFile.length()) + ")", "file");
        }
        if (sourceFile.length() == 0) {
            throw new ValidationException("Selected resume file is empty (0 bytes).", "file");
        }

        // 3. Text Extraction via Apache PDFBox / Apache POI
        ResumeParser parser = ResumeParserFactory.getParserForFile(sourceFile);
        String extractedText;
        try {
            extractedText = parser.extractText(sourceFile);
        } catch (Exception e) {
            throw new ResumeProcessingException("Corrupted document or failed to extract text: " + e.getMessage(), e);
        }

        if (extractedText == null || extractedText.trim().isEmpty()) {
            throw new ResumeProcessingException("No readable text found in the document. Scanned images without OCR are unsupported.");
        }

        // 4. Secure local storage copy
        String safeName = UUID.randomUUID() + "_" + sourceFile.getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        Path destPath = Paths.get(storageDir, safeName);
        try {
            Files.copy(sourceFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new ResumeProcessingException("Failed to persist resume to application storage: " + e.getMessage(), e);
        }

        // 5. Versioning
        int version = 1;
        if (DatabaseConnection.getInstance().isAvailable()) {
            version = resumeDAO.getNextVersionNumber(studentId);
        } else {
            version = (int) mockStore.resumes.values().stream()
                    .filter(r -> r.getStudentId() == studentId)
                    .count() + 1;
        }

        Resume.FileType type = ext.equalsIgnoreCase("docx") ? Resume.FileType.DOCX : Resume.FileType.PDF;
        Resume resume = new Resume(studentId, sourceFile.getName(), destPath.toAbsolutePath().toString(),
                type, sourceFile.length(), extractedText, version);
        resume.setUploadedAt(LocalDateTime.now());
        resume.setCurrent(true);

        if (DatabaseConnection.getInstance().isAvailable()) {
            int resumeId = resumeDAO.create(resume);
            resume.setId(resumeId);
        } else {
            // Mark older resumes of this student as non-current
            mockStore.resumes.values().stream()
                    .filter(r -> r.getStudentId() == studentId)
                    .forEach(r -> r.setCurrent(false));

            int resumeId = mockStore.nextResumeId();
            resume.setId(resumeId);
            mockStore.resumes.put(resumeId, resume);
        }

        return resume;
    }

    public Optional<Resume> getCurrentResume(int studentId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return resumeDAO.findCurrentByStudent(studentId);
        }
        return mockStore.resumes.values().stream()
                .filter(r -> r.getStudentId() == studentId && r.isCurrent())
                .findFirst();
    }

    public List<Resume> getResumeHistory(int studentId) {
        if (DatabaseConnection.getInstance().isAvailable()) {
            return resumeDAO.findByStudent(studentId);
        }
        return mockStore.resumes.values().stream()
                .filter(r -> r.getStudentId() == studentId)
                .sorted((a, b) -> Integer.compare(b.getVersion(), a.getVersion()))
                .collect(Collectors.toList());
    }
}
