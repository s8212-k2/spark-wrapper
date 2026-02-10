package com.sparkwrapper.util;

import java.nio.file.Path;
import java.nio.file.Paths;

public class ValidationUtil {

    private ValidationUtil() {
        // Utility class
    }

    /**
     * Validates that a file path is safe and doesn't contain directory traversal attempts
     */
    public static boolean isValidFilePath(String filePath) {
        if (filePath == null || filePath.trim().isEmpty()) {
            return false;
        }
        
        // Check for directory traversal attempts
        if (filePath.contains("..") || filePath.contains("~")) {
            return false;
        }
        
        try {
            Path path = Paths.get(filePath);
            return path.isAbsolute() || !path.toString().contains("..");
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validates dataset name
     */
    public static boolean isValidDatasetName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        
        // Allow alphanumeric, underscore, and hyphen
        return name.matches("[a-zA-Z0-9_-]+");
    }

    /**
     * Sanitizes SQL input to prevent basic injection
     */
    public static String sanitizeSqlInput(String input) {
        if (input == null) {
            return "";
        }
        
        // Remove potential dangerous characters
        return input.replaceAll("[;\\\\]", "");
    }

    /**
     * Validates that a string is not null or empty
     */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    /**
     * Validates file size
     */
    public static boolean isValidFileSize(long size, long maxSize) {
        return size > 0 && size <= maxSize;
    }
}
