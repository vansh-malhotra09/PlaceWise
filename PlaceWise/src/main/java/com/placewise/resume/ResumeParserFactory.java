package com.placewise.resume;

import com.placewise.exception.ResumeProcessingException;

import java.io.File;
import java.util.List;

/**
 * Factory for creating the appropriate ResumeParser based on file extension.
 */
public class ResumeParserFactory {

    private static final List<ResumeParser> PARSERS = List.of(
            new PDFResumeParser(),
            new DOCXResumeParser()
    );

    public static ResumeParser getParser(String fileExtension) {
        if (fileExtension == null || fileExtension.trim().isEmpty()) {
            throw new ResumeProcessingException("File extension cannot be empty.");
        }

        String ext = fileExtension.trim().toLowerCase().replace(".", "");
        return PARSERS.stream()
                .filter(p -> p.supports(ext))
                .findFirst()
                .orElseThrow(() -> new ResumeProcessingException(
                        "Unsupported resume format: ." + ext + ". PlaceWise accepts .pdf and .docx files only."));
    }

    public static ResumeParser getParserForFile(File file) {
        if (file == null) {
            throw new ResumeProcessingException("File reference is null.");
        }
        String name = file.getName();
        int dot = name.lastIndexOf('.');
        if (dot == -1 || dot == name.length() - 1) {
            throw new ResumeProcessingException("File has no extension: " + name);
        }
        return getParser(name.substring(dot + 1));
    }
}
