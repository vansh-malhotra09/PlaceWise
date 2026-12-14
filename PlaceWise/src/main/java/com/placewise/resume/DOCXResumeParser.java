package com.placewise.resume;

import com.placewise.exception.ResumeProcessingException;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.File;
import java.io.FileInputStream;

/**
 * Extracts resume text from Microsoft Word DOCX documents using Apache POI.
 */
public class DOCXResumeParser implements ResumeParser {

    @Override
    public String extractText(File file) throws ResumeProcessingException {
        if (file == null || !file.exists()) {
            throw new ResumeProcessingException("Resume DOCX file does not exist or is null.");
        }
        if (file.length() == 0) {
            throw new ResumeProcessingException("Resume DOCX file is empty (0 bytes).");
        }

        try (FileInputStream fis = new FileInputStream(file);
             XWPFDocument document = new XWPFDocument(fis);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {

            String text = extractor.getText();
            if (text == null || text.trim().isEmpty()) {
                throw new ResumeProcessingException("No readable text found in DOCX resume.");
            }
            return text.trim();
        } catch (ResumeProcessingException e) {
            throw e;
        } catch (Exception e) {
            throw new ResumeProcessingException("Failed to extract text from DOCX resume: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean supports(String fileExtension) {
        return fileExtension != null && "docx".equalsIgnoreCase(fileExtension.trim().replace(".", ""));
    }
}
