package com.placewise.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

/**
 * Utility class for file system operations including reading, writing,
 * copying, and validating files.
 */
public final class FileUtil {

    private FileUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Extracts the file extension from a filename (including the dot).
     *
     * @param fileName the file name
     * @return the extension (e.g., ".pdf") or empty string if none
     */
    public static String getFileExtension(String fileName) {
        if (fileName == null || fileName.isEmpty()) return "";
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot < 0 || lastDot == fileName.length() - 1) return "";
        return fileName.substring(lastDot).toLowerCase();
    }

    /**
     * Validates that a file size does not exceed the maximum allowed (10 MB).
     *
     * @param fileSizeBytes the file size in bytes
     * @return true if the file size is within the 10 MB limit
     */
    public static boolean isValidFileSize(long fileSizeBytes) {
        return fileSizeBytes > 0 && fileSizeBytes <= Constants.MAX_FILE_SIZE_BYTES;
    }

    /**
     * Creates a directory and all parent directories if they do not exist.
     *
     * @param dirPath the directory path to create
     * @return true if the directory exists or was created successfully
     */
    public static boolean createDirectoryIfNotExists(String dirPath) {
        try {
            Files.createDirectories(Path.of(dirPath));
            return true;
        } catch (IOException e) {
            System.err.println("Failed to create directory: " + dirPath + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Creates a directory and all parent directories if they do not exist.
     *
     * @param dirPath the directory path to create
     * @return true if the directory exists or was created successfully
     */
    public static boolean createDirectoryIfNotExists(Path dirPath) {
        try {
            Files.createDirectories(dirPath);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to create directory: " + dirPath + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Generates a unique filename using UUID with the original file's extension.
     *
     * @param originalFileName the original file name to derive the extension from
     * @return a UUID-based unique filename (e.g., "a1b2c3d4-...-e5f6.pdf")
     */
    public static String generateUniqueFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        return UUID.randomUUID().toString() + extension;
    }

    /**
     * Copies a file to a target directory, creating the directory if needed.
     *
     * @param sourcePath the source file path
     * @param targetDir  the target directory path
     * @param newFileName the new file name in the target directory
     * @return the path to the copied file
     * @throws IOException if the copy fails
     */
    public static Path copyFileToStorage(Path sourcePath, Path targetDir, String newFileName) throws IOException {
        createDirectoryIfNotExists(targetDir);
        Path targetPath = targetDir.resolve(newFileName);
        Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
        return targetPath;
    }

    /**
     * Copies a file to a target directory with a UUID-generated name.
     *
     * @param sourcePath the source file path
     * @param targetDir  the target directory path
     * @return the path to the copied file
     * @throws IOException if the copy fails
     */
    public static Path copyFileToStorage(Path sourcePath, Path targetDir) throws IOException {
        String uniqueName = generateUniqueFileName(sourcePath.getFileName().toString());
        return copyFileToStorage(sourcePath, targetDir, uniqueName);
    }

    /**
     * Deletes a file if it exists.
     *
     * @param filePath the path to the file to delete
     * @return true if the file was deleted or didn't exist
     */
    public static boolean deleteFile(String filePath) {
        try {
            return Files.deleteIfExists(Path.of(filePath));
        } catch (IOException e) {
            System.err.println("Failed to delete file: " + filePath + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Deletes a file if it exists.
     *
     * @param filePath the path to the file to delete
     * @return true if the file was deleted or didn't exist
     */
    public static boolean deleteFile(Path filePath) {
        try {
            return Files.deleteIfExists(filePath);
        } catch (IOException e) {
            System.err.println("Failed to delete file: " + filePath + " - " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads all bytes from a file.
     *
     * @param filePath the path to the file to read
     * @return the file contents as a byte array
     * @throws IOException if the file cannot be read
     */
    public static byte[] readFileBytes(String filePath) throws IOException {
        return Files.readAllBytes(Path.of(filePath));
    }

    /**
     * Reads all bytes from a file.
     *
     * @param filePath the path to the file to read
     * @return the file contents as a byte array
     * @throws IOException if the file cannot be read
     */
    public static byte[] readFileBytes(Path filePath) throws IOException {
        return Files.readAllBytes(filePath);
    }

    /**
     * Returns a human-readable file size string (e.g., "1.5 MB", "800 KB").
     *
     * @param sizeInBytes the file size in bytes
     * @return formatted size string
     */
    public static String getHumanReadableFileSize(long sizeInBytes) {
        if (sizeInBytes < 0) return "0 B";
        if (sizeInBytes < 1024) {
            return sizeInBytes + " B";
        } else if (sizeInBytes < 1024 * 1024) {
            return String.format("%.1f KB", sizeInBytes / 1024.0);
        } else if (sizeInBytes < 1024L * 1024 * 1024) {
            return String.format("%.1f MB", sizeInBytes / (1024.0 * 1024));
        } else {
            return String.format("%.1f GB", sizeInBytes / (1024.0 * 1024 * 1024));
        }
    }

    /**
     * Checks if a file exists at the given path.
     *
     * @param filePath the path to check
     * @return true if the file exists
     */
    public static boolean fileExists(String filePath) {
        return filePath != null && Files.exists(Path.of(filePath));
    }

    public static String getFileExtension(File file) {
        return file != null ? getFileExtension(file.getName()) : "";
    }

    public static boolean isValidFileSize(File file) {
        return file != null && isValidFileSize(file.length());
    }
}
