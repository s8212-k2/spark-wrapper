package com.sparkwrapper.ui.views;

import com.sparkwrapper.model.DatasetInfo;
import com.sparkwrapper.service.DataFrameService;
import com.sparkwrapper.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Map;

@Route(value = "datasets", layout = MainLayout.class)
@PageTitle("Datasets | Spark Wrapper")
public class DatasetManagementView extends VerticalLayout {

    private final DataFrameService dataFrameService;
    private Grid<DatasetInfo> datasetGrid;

    public DatasetManagementView(DataFrameService dataFrameService) {
        this.dataFrameService = dataFrameService;
        
        setSizeFull();
        setPadding(true);
        
        add(new H2("Dataset Management"));
        
        createDatasetGrid();
        refreshGrid();
    }

    private void createDatasetGrid() {
        datasetGrid = new Grid<>(DatasetInfo.class, false);
        datasetGrid.setSizeFull();
        
        datasetGrid.addColumn(DatasetInfo::getName).setHeader("Dataset Name").setAutoWidth(true);
        datasetGrid.addColumn(DatasetInfo::getFormat).setHeader("Format").setAutoWidth(true);
        datasetGrid.addColumn(DatasetInfo::getRowCount).setHeader("Rows").setAutoWidth(true);
        datasetGrid.addColumn(DatasetInfo::getColumnCount).setHeader("Columns").setAutoWidth(true);
        datasetGrid.addColumn(info -> formatSize(info.getSizeInBytes()))
                .setHeader("Size").setAutoWidth(true);
        datasetGrid.addColumn(info -> info.getLoadedAt().toString())
                .setHeader("Loaded At").setAutoWidth(true);
        
        datasetGrid.addColumn(new ComponentRenderer<>(this::createActionsLayout))
                .setHeader("Actions").setAutoWidth(true);
        
        datasetGrid.addItemClickListener(event -> showDatasetDetails(event.getItem()));
        
        add(datasetGrid);
    }

    private HorizontalLayout createActionsLayout(DatasetInfo info) {
        Button viewButton = new Button("View", event -> showDataPreview(info));
        viewButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        
        Button renameButton = new Button("Rename", event -> showRenameDialog(info));
        renameButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        
        Button deleteButton = new Button("Delete", event -> deleteDataset(info));
        deleteButton.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        
        return new HorizontalLayout(viewButton, renameButton, deleteButton);
    }

    private void showDatasetDetails(DatasetInfo info) {
        Dialog dialog = new Dialog();
        dialog.setWidth("600px");
        
        VerticalLayout layout = new VerticalLayout();
        layout.add(new H3("Dataset Details: " + info.getName()));
        layout.add(new Paragraph("Path: " + info.getPath()));
        layout.add(new Paragraph("Format: " + info.getFormat()));
        layout.add(new Paragraph("Rows: " + info.getRowCount()));
        layout.add(new Paragraph("Columns: " + info.getColumnCount()));
        layout.add(new Paragraph("Size: " + formatSize(info.getSizeInBytes())));
        layout.add(new Paragraph("Loaded: " + info.getLoadedAt()));
        
        H3 schemaTitle = new H3("Schema");
        layout.add(schemaTitle);
        
        Grid<DatasetInfo.ColumnInfo> schemaGrid = new Grid<>(DatasetInfo.ColumnInfo.class, false);
        schemaGrid.addColumn(DatasetInfo.ColumnInfo::getName).setHeader("Column Name");
        schemaGrid.addColumn(DatasetInfo.ColumnInfo::getDataType).setHeader("Data Type");
        schemaGrid.addColumn(col -> col.isNullable() ? "Yes" : "No").setHeader("Nullable");
        schemaGrid.setItems(info.getSchema());
        schemaGrid.setHeight("300px");
        
        layout.add(schemaGrid);
        
        Button closeButton = new Button("Close", e -> dialog.close());
        layout.add(closeButton);
        
        dialog.add(layout);
        dialog.open();
    }

    private void showDataPreview(DatasetInfo info) {
        Dialog dialog = new Dialog();
        dialog.setWidth("90%");
        dialog.setHeight("80%");
        
        VerticalLayout layout = new VerticalLayout();
        layout.setSizeFull();
        layout.add(new H3("Data Preview: " + info.getName()));
        
        try {
            List<Map<String, Object>> data = dataFrameService.getDataPreview(info.getName(), 100);
            
            if (data.isEmpty()) {
                layout.add(new Paragraph("No data to display"));
            } else {
                Grid<Map<String, Object>> dataGrid = new Grid<>();
                dataGrid.setSizeFull();
                
                // Add columns dynamically
                Map<String, Object> firstRow = data.get(0);
                for (String columnName : firstRow.keySet()) {
                    dataGrid.addColumn(row -> row.get(columnName))
                            .setHeader(columnName)
                            .setAutoWidth(true)
                            .setResizable(true);
                }
                
                dataGrid.setItems(data);
                layout.add(dataGrid);
            }
            
        } catch (Exception e) {
            showError("Failed to load preview: " + e.getMessage());
        }
        
        Button closeButton = new Button("Close", e -> dialog.close());
        layout.add(closeButton);
        
        dialog.add(layout);
        dialog.open();
    }

    private void showRenameDialog(DatasetInfo info) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Rename Dataset");
        
        VerticalLayout layout = new VerticalLayout();
        
        TextField newNameField = new TextField("New Name");
        newNameField.setValue(info.getName());
        newNameField.setWidthFull();
        
        Button saveButton = new Button("Rename", event -> {
            String newName = newNameField.getValue();
            if (newName != null && !newName.trim().isEmpty() && !newName.equals(info.getName())) {
                try {
                    dataFrameService.renameDataset(info.getName(), newName);
                    showSuccess("Dataset renamed successfully");
                    refreshGrid();
                    dialog.close();
                } catch (Exception e) {
                    showError("Failed to rename dataset: " + e.getMessage());
                }
            }
        });
        saveButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        
        Button cancelButton = new Button("Cancel", event -> dialog.close());
        
        HorizontalLayout buttons = new HorizontalLayout(saveButton, cancelButton);
        layout.add(newNameField, buttons);
        
        dialog.add(layout);
        dialog.open();
    }

    private void deleteDataset(DatasetInfo info) {
        Dialog confirmDialog = new Dialog();
        confirmDialog.setHeaderTitle("Confirm Delete");
        
        VerticalLayout layout = new VerticalLayout();
        layout.add(new Paragraph("Are you sure you want to delete dataset '" + info.getName() + "'?"));
        
        Button deleteButton = new Button("Delete", event -> {
            try {
                dataFrameService.removeDataset(info.getName());
                showSuccess("Dataset deleted successfully");
                refreshGrid();
                confirmDialog.close();
            } catch (Exception e) {
                showError("Failed to delete dataset: " + e.getMessage());
            }
        });
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR);
        
        Button cancelButton = new Button("Cancel", event -> confirmDialog.close());
        
        HorizontalLayout buttons = new HorizontalLayout(deleteButton, cancelButton);
        layout.add(buttons);
        
        confirmDialog.add(layout);
        confirmDialog.open();
    }

    private void refreshGrid() {
        datasetGrid.setItems(dataFrameService.getAllDatasets());
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        int exp = (int) (Math.log(bytes) / Math.log(1024));
        char pre = "KMGTPE".charAt(exp - 1);
        return String.format("%.1f %sB", bytes / Math.pow(1024, exp), pre);
    }

    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
