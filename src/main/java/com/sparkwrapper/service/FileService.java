package com.sparkwrapper.service;

import com.sparkwrapper.config.SparkConfig;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class FileService {

    private final SparkConfig sparkConfig;
    private static final List<String> SUPPORTED_FORMATS = 
            Arrays.asList("csv", "json", "parquet", "orc", "txt");

    public FileService(SparkConfig sparkConfig) {
        this.sparkConfig = sparkConfig;
        initializeDirectories();
    }

    private void initializeDirectories() {
        try {
            Files.createDirectories(Paths.get(sparkConfig.getUploadDirectory()));
            Files.createDirectories(Paths.get(sparkConfig.getTempDirectory()));
            Files.createDirectories(Paths.get("exports"));
            log.info("Initialized directories");
        } catch (IOException e) {
            log.error("Failed to create directories", e);
        }
    }

    public String uploadFile(MultipartFile file) {
        try {
            if (file.isEmpty()) {
                throw new IllegalArgumentException("File is empty");
            }
            
            String fileName = file.getOriginalFilename();
            if (fileName == null) {
                throw new IllegalArgumentException("Invalid file name");
            }
            
            // Validate file format
            String format = getFileFormat(fileName);
            if (!SUPPORTED_FORMATS.contains(format)) {
                throw new IllegalArgumentException("Unsupported file format: " + format);
            }
            
            // Create unique file name
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
            Path destinationPath = Paths.get(sparkConfig.getUploadDirectory(), uniqueFileName);
            
            // Copy file
            Files.copy(file.getInputStream(), destinationPath, 
                    StandardCopyOption.REPLACE_EXISTING);
            
            log.info("File uploaded successfully: {}", destinationPath);
            return destinationPath.toString();
            
        } catch (IOException e) {
            log.error("Failed to upload file", e);
            throw new RuntimeException("Failed to upload file: " + e.getMessage(), e);
        }
    }
    
    public String saveUploadedFile(InputStream inputStream, String fileName) {
        try {
            if (fileName == null) {
                throw new IllegalArgumentException("Invalid file name");
            }
            
            // Validate file format
            String format = getFileFormat(fileName);
            if (!SUPPORTED_FORMATS.contains(format)) {
                throw new IllegalArgumentException("Unsupported file format: " + format);
            }
            
            // Create unique file name
            String uniqueFileName = System.currentTimeMillis() + "_" + fileName;
            Path destinationPath = Paths.get(sparkConfig.getUploadDirectory(), uniqueFileName);
            
            // Copy file from input stream
            Files.copy(inputStream, destinationPath, StandardCopyOption.REPLACE_EXISTING);
            
            log.info("File saved successfully: {}", destinationPath);
            return destinationPath.toString();
            
        } catch (IOException e) {
            log.error("Failed to save uploaded file", e);
            throw new RuntimeException("Failed to save file: " + e.getMessage(), e);
        }
    }

    public List<FileInfo> listFiles(String directory) {
        try {
            Path dirPath = Paths.get(directory);
            if (!Files.exists(dirPath)) {
                return List.of();
            }
            
            return Files.list(dirPath)
                    .filter(Files::isRegularFile)
                    .map(this::createFileInfo)
                    .collect(Collectors.toList());
                    
        } catch (IOException e) {
            log.error("Failed to list files in directory: {}", directory, e);
            return List.of();
        }
    }

    public List<FileInfo> listFilesRecursive(String directory) {
        try {
            Path dirPath = Paths.get(directory);
            if (!Files.exists(dirPath)) {
                return List.of();
            }
            
            return Files.walk(dirPath)
                    .filter(Files::isRegularFile)
                    .map(this::createFileInfo)
                    .collect(Collectors.toList());
                    
        } catch (IOException e) {
            log.error("Failed to list files recursively in directory: {}", directory, e);
            return List.of();
        }
    }

    public boolean validateFilePath(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.exists(path) && Files.isRegularFile(path);
        } catch (Exception e) {
            return false;
        }
    }

    public String getFileFormat(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0 && lastDot < fileName.length() - 1) {
            return fileName.substring(lastDot + 1).toLowerCase();
        }
        return "unknown";
    }

    public long getFileSize(String filePath) {
        try {
            return Files.size(Paths.get(filePath));
        } catch (IOException e) {
            log.warn("Failed to get file size: {}", filePath);
            return 0;
        }
    }

    private FileInfo createFileInfo(Path path) {
        File file = path.toFile();
        return new FileInfo(
                file.getName(),
                path.toString(),
                getFileFormat(file.getName()),
                file.length()
        );
    }

    public static class FileInfo {
        private final String name;
        private final String path;
        private final String format;
        private final long size;

        public FileInfo(String name, String path, String format, long size) {
            this.name = name;
            this.path = path;
            this.format = format;
            this.size = size;
        }

        public String getName() { return name; }
        public String getPath() { return path; }
        public String getFormat() { return format; }
        public long getSize() { return size; }
    }
}
