package com.sparkwrapper.api;

import com.sparkwrapper.service.DataFrameService;
import com.sparkwrapper.service.FileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileService fileService;
    private final DataFrameService dataFrameService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "datasetName", required = false) String datasetName,
            @RequestParam("format") String format) {
        try {
            String uploadedFilePath = fileService.uploadFile(file);
            
            // If dataset name is not provided, extract it from the uploaded file path
            if (datasetName == null || datasetName.trim().isEmpty()) {
                datasetName = extractDatasetNameFromPath(uploadedFilePath);
            }
            
            dataFrameService.loadFile(uploadedFilePath, format, datasetName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File uploaded and loaded successfully");
            response.put("datasetName", datasetName);
            response.put("filePath", uploadedFilePath);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/load")
    public ResponseEntity<Map<String, Object>> loadFile(
            @RequestParam("filePath") String filePath,
            @RequestParam(value = "datasetName", required = false) String datasetName,
            @RequestParam("format") String format) {
        try {
            // If dataset name is not provided, extract it from the file path
            if (datasetName == null || datasetName.trim().isEmpty()) {
                datasetName = extractDatasetNameFromPath(filePath);
            }
            
            dataFrameService.loadFile(filePath, format, datasetName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File loaded successfully");
            response.put("datasetName", datasetName);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
    
    /**
     * Extracts dataset name from file path by getting the filename without extension
     */
    private String extractDatasetNameFromPath(String filePath) {
        File file = new File(filePath);
        String fileName = file.getName();
        
        // Remove file extension
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex > 0) {
            fileName = fileName.substring(0, lastDotIndex);
        }
        
        // Replace hyphens and spaces with underscores for valid dataset names
        fileName = fileName.replaceAll("[\\s-]+", "_");
        
        return fileName;
    }
}
