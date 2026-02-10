package com.sparkwrapper.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ValidationUtilTest {

    @Test
    void testIsValidFilePath() {
        assertTrue(ValidationUtil.isValidFilePath("/absolute/path/to/file.csv"));
        assertFalse(ValidationUtil.isValidFilePath("../path/traversal"));
        assertFalse(ValidationUtil.isValidFilePath("~/home/file"));
        assertFalse(ValidationUtil.isValidFilePath(null));
        assertFalse(ValidationUtil.isValidFilePath(""));
    }

    @Test
    void testIsValidDatasetName() {
        assertTrue(ValidationUtil.isValidDatasetName("my_dataset"));
        assertTrue(ValidationUtil.isValidDatasetName("dataset-123"));
        assertTrue(ValidationUtil.isValidDatasetName("Dataset_2024"));
        assertFalse(ValidationUtil.isValidDatasetName("dataset with spaces"));
        assertFalse(ValidationUtil.isValidDatasetName("dataset@special"));
        assertFalse(ValidationUtil.isValidDatasetName(null));
        assertFalse(ValidationUtil.isValidDatasetName(""));
    }

    @Test
    void testSanitizeSqlInput() {
        assertEquals("SELECT * FROM table", 
                ValidationUtil.sanitizeSqlInput("SELECT * FROM table"));
        assertEquals("SELECT * FROM table WHERE id = 1", 
                ValidationUtil.sanitizeSqlInput("SELECT * FROM table; WHERE id = 1"));
        assertEquals("", ValidationUtil.sanitizeSqlInput(null));
    }

    @Test
    void testIsNotEmpty() {
        assertTrue(ValidationUtil.isNotEmpty("value"));
        assertFalse(ValidationUtil.isNotEmpty(null));
        assertFalse(ValidationUtil.isNotEmpty(""));
        assertFalse(ValidationUtil.isNotEmpty("   "));
    }

    @Test
    void testIsValidFileSize() {
        assertTrue(ValidationUtil.isValidFileSize(1000, 10000));
        assertFalse(ValidationUtil.isValidFileSize(15000, 10000));
        assertFalse(ValidationUtil.isValidFileSize(0, 10000));
        assertFalse(ValidationUtil.isValidFileSize(-100, 10000));
    }
}
