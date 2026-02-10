package com.sparkwrapper.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class ExportService {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter FILE_DATE_FORMAT = 
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    public File exportToCsv(List<Map<String, Object>> data, String[] columns, String fileName) {
        try {
            String timestamp = LocalDateTime.now().format(FILE_DATE_FORMAT);
            String fullFileName = fileName != null ? fileName : "export_" + timestamp + ".csv";
            Path filePath = Paths.get("exports", fullFileName);
            Files.createDirectories(filePath.getParent());
            
            try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
                // Write header
                writer.write(String.join(",", columns));
                writer.newLine();
                
                // Write data
                for (Map<String, Object> row : data) {
                    String line = String.join(",", 
                            java.util.Arrays.stream(columns)
                                    .map(col -> escapeCSV(String.valueOf(row.get(col))))
                                    .toArray(String[]::new));
                    writer.write(line);
                    writer.newLine();
                }
            }
            
            log.info("Exported {} rows to CSV: {}", data.size(), filePath);
            return filePath.toFile();
            
        } catch (Exception e) {
            log.error("Failed to export to CSV", e);
            throw new RuntimeException("Failed to export to CSV: " + e.getMessage(), e);
        }
    }

    public File exportToJson(List<Map<String, Object>> data, String fileName) {
        try {
            String timestamp = LocalDateTime.now().format(FILE_DATE_FORMAT);
            String fullFileName = fileName != null ? fileName : "export_" + timestamp + ".json";
            Path filePath = Paths.get("exports", fullFileName);
            Files.createDirectories(filePath.getParent());
            
            objectMapper.writerWithDefaultPrettyPrinter()
                    .writeValue(filePath.toFile(), data);
            
            log.info("Exported {} rows to JSON: {}", data.size(), filePath);
            return filePath.toFile();
            
        } catch (Exception e) {
            log.error("Failed to export to JSON", e);
            throw new RuntimeException("Failed to export to JSON: " + e.getMessage(), e);
        }
    }

    public File exportToExcel(List<Map<String, Object>> data, String[] columns, String fileName) {
        try {
            String timestamp = LocalDateTime.now().format(FILE_DATE_FORMAT);
            String fullFileName = fileName != null ? fileName : "export_" + timestamp + ".xlsx";
            Path filePath = Paths.get("exports", fullFileName);
            Files.createDirectories(filePath.getParent());
            
            try (Workbook workbook = new XSSFWorkbook()) {
                Sheet sheet = workbook.createSheet("Data");
                
                // Create header row
                Row headerRow = sheet.createRow(0);
                CellStyle headerStyle = workbook.createCellStyle();
                Font headerFont = workbook.createFont();
                headerFont.setBold(true);
                headerStyle.setFont(headerFont);
                
                for (int i = 0; i < columns.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(columns[i]);
                    cell.setCellStyle(headerStyle);
                }
                
                // Create data rows
                int rowNum = 1;
                for (Map<String, Object> rowData : data) {
                    Row row = sheet.createRow(rowNum++);
                    for (int i = 0; i < columns.length; i++) {
                        Cell cell = row.createCell(i);
                        Object value = rowData.get(columns[i]);
                        if (value != null) {
                            cell.setCellValue(String.valueOf(value));
                        }
                    }
                }
                
                // Auto-size columns
                for (int i = 0; i < columns.length; i++) {
                    sheet.autoSizeColumn(i);
                }
                
                // Write to file
                try (FileOutputStream fileOut = new FileOutputStream(filePath.toFile())) {
                    workbook.write(fileOut);
                }
            }
            
            log.info("Exported {} rows to Excel: {}", data.size(), filePath);
            return filePath.toFile();
            
        } catch (Exception e) {
            log.error("Failed to export to Excel", e);
            throw new RuntimeException("Failed to export to Excel: " + e.getMessage(), e);
        }
    }

    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
