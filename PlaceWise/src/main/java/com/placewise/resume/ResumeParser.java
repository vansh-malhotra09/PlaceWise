package com.placewise.resume;

import java.io.File;

/**
 * Strategy interface for parsing text content from resume documents.
 */
public interface ResumeParser {

    /**
     * Extracts plain text from the given resume file.
     *
     * @param file the resume file on disk
     * @return clean extracted text content
     * @throws Exception if extraction fails
     */
    String extractText(File file) throws Exception;

    /**
     * Returns true if this parser can handle the given file extension.
     */
    boolean supports(String fileExtension);
}
