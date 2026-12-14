package com.placewise.resume;

import com.placewise.exception.ResumeProcessingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;

/**
 * Extracts resume text from PDF documents using Apache PDFBox 3.x.
 */
public class PDFResumeParser implements ResumeParser {

    @Override
    public String extractText(File file) throws ResumeProcessingException {
        if (file == null || !file.exists()) {
            throw new ResumeProcessingException("Resume PDF file does not exist or is null.");
        }
        if (file.length() == 0) {
            throw new ResumeProcessingException("Resume PDF file is empty (0 bytes).");
        }

        try (PDDocument document = Loader.loadPDF(file)) {
            if (document.isEncrypted()) {
                throw new ResumeProcessingException("Password-protected or encrypted PDF resumes are not supported.");
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);

            if (text == null || text.trim().isEmpty()) {
                throw new ResumeProcessingException("No readable text found in PDF. Scanned images without OCR are unsupported.");
            }
            return text.trim();
        } catch (ResumeProcessingException e) {
            throw e;
        } catch (Exception e) {
            throw new ResumeProcessingException("Failed to extract text from PDF resume: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean supports(String fileExtension) {
        return fileExtension != null && "pdf".equalsIgnoreCase(fileExtension.trim().replace(".", ""));
    }
}
