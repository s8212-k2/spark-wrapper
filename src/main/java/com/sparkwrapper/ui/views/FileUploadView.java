package com.sparkwrapper.ui.views;

import com.sparkwrapper.model.DatasetInfo;
import com.sparkwrapper.service.DataFrameService;
import com.sparkwrapper.service.FileService;
import com.sparkwrapper.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.component.upload.receivers.MemoryBuffer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.UI;

import java.io.InputStream;

@Route(value = "upload", layout = MainLayout.class)
@PageTitle("Load Data | Spark Wrapper")
public class FileUploadView extends VerticalLayout {

    private final FileService fileService;
    private final DataFrameService dataFrameService;
    
    private TextField filePathField;
    private TextField datasetNameField;
    private ComboBox<String> formatComboBox;
    private Button loadButton;

    public FileUploadView(FileService fileService, DataFrameService dataFrameService) {
        this.fileService = fileService;
        this.dataFrameService = dataFrameService;
        
        setSizeFull();
        setPadding(true);
        
        add(new H2("Load Data"));
        
        createFileUploadSection();
        createFilePathSection();
    }

    private void createFileUploadSection() {
        H2 uploadTitle = new H2("Upload File");
        uploadTitle.getStyle().set("font-size", "1.2em");
        
        MemoryBuffer buffer = new MemoryBuffer();
        Upload upload = new Upload(buffer);
        upload.setAcceptedFileTypes(".csv", ".json", ".parquet", ".orc", ".txt");
        upload.setMaxFiles(1);
        upload.setMaxFileSize(10 * 1024 * 1024 * 1024); // 10GB
        
        TextField uploadDatasetName = new TextField("Dataset Name (Optional)");
        uploadDatasetName.setPlaceholder("Leave empty to use filename");
        uploadDatasetName.setHelperText("If not provided, the filename will be used");
        uploadDatasetName.setWidthFull();
        
        upload.addSucceededListener(event -> {
            try {
                String fileName = event.getFileName();
                String format = fileService.getFileFormat(fileName);
                
                // Get the uploaded file content
                InputStream inputStream = buffer.getInputStream();
                
                // Auto-generate dataset name from filename if not provided
                String datasetName = uploadDatasetName.getValue();
                if (datasetName == null || datasetName.trim().isEmpty()) {
                    datasetName = extractDatasetNameFromPath(fileName);
                }
                
                Notification.show("File uploaded: " + fileName + ". Processing...", 
                        3000, Notification.Position.MIDDLE);
                
                // Save the uploaded file to temp directory
                String uploadedFilePath = fileService.saveUploadedFile(inputStream, fileName);
                
                // Load the file into Spark
                dataFrameService.loadFile(uploadedFilePath, format, datasetName);
                
                showSuccess(String.format("Dataset '%s' loaded successfully!", datasetName));
                
                // Clear the field
                uploadDatasetName.clear();
                
                // Navigate to datasets view to show the newly loaded dataset
                UI.getCurrent().navigate("datasets");
                
            } catch (Exception e) {
                showError("Failed to upload and load file: " + e.getMessage());
            }
        });
        
        upload.addFileRejectedListener(event -> {
            showError("File rejected: " + event.getErrorMessage());
        });
        
        add(uploadTitle, uploadDatasetName, upload);
    }

    private void createFilePathSection() {
        H2 pathTitle = new H2("Load from File Path");
        pathTitle.getStyle().set("font-size", "1.2em");
        pathTitle.getStyle().set("margin-top", "30px");
        
        filePathField = new TextField("File Path");
        filePathField.setPlaceholder("/path/to/your/file.csv");
        filePathField.setWidthFull();
        filePathField.setRequired(true);
        
        formatComboBox = new ComboBox<>("File Format");
        formatComboBox.setItems("csv", "json", "parquet", "orc", "text");
        formatComboBox.setValue("csv");
        formatComboBox.setRequired(true);
        
        datasetNameField = new TextField("Dataset Name (Optional)");
        datasetNameField.setPlaceholder("Leave empty to use filename");
        datasetNameField.setHelperText("If not provided, the filename will be used");
        
        loadButton = new Button("Load Data", event -> loadFile());
        loadButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button browseButton = new Button("Browse", event -> {
            // In a real implementation, this would open a file browser dialog
            showInfo("File browser not implemented. Please enter the file path manually.");
        });
        
        HorizontalLayout pathLayout = new HorizontalLayout(filePathField, browseButton);
        pathLayout.setWidthFull();
        pathLayout.expand(filePathField);
        pathLayout.setAlignItems(Alignment.END);
        
        HorizontalLayout formLayout = new HorizontalLayout(formatComboBox, datasetNameField);
        formLayout.setWidthFull();
        
        add(pathTitle, pathLayout, formLayout, loadButton);
    }

    private void loadFile() {
        String filePath = filePathField.getValue();
        String format = formatComboBox.getValue();
        String datasetName = datasetNameField.getValue();
        
        // Validation
        if (filePath == null || filePath.trim().isEmpty()) {
            showError("Please enter a file path");
            return;
        }
        
        // Auto-generate dataset name from filename if not provided
        if (datasetName == null || datasetName.trim().isEmpty()) {
            datasetName = extractDatasetNameFromPath(filePath);
        }
        
        if (!fileService.validateFilePath(filePath)) {
            showError("File not found: " + filePath);
            return;
        }
        
        try {
            loadButton.setEnabled(false);
            loadButton.setText("Loading...");
            
            DatasetInfo info = dataFrameService.loadFile(filePath, format, datasetName);
            
            showSuccess(String.format("Dataset '%s' loaded successfully! Rows: %d, Columns: %d",
                    datasetName, info.getRowCount(), info.getColumnCount()));
            
            // Clear fields
            filePathField.clear();
            datasetNameField.clear();
            
            // Navigate to datasets view to show the newly loaded dataset
            UI.getCurrent().navigate("datasets");
            
        } catch (Exception e) {
            showError("Failed to load file: " + e.getMessage());
        } finally {
            loadButton.setEnabled(true);
            loadButton.setText("Load Data");
        }
    }

    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }

    private void showInfo(String message) {
        Notification.show(message, 3000, Notification.Position.MIDDLE);
    }
    
    /**
     * Extracts dataset name from file path by getting the filename without extension
     */
    private String extractDatasetNameFromPath(String filePath) {
        String fileName = filePath;
        
        // Get just the filename if it's a full path
        int lastSlash = Math.max(filePath.lastIndexOf('/'), filePath.lastIndexOf('\\'));
        if (lastSlash >= 0) {
            fileName = filePath.substring(lastSlash + 1);
        }
        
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
