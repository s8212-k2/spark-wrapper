package com.sparkwrapper.ui.views;

import com.sparkwrapper.model.QueryHistory;
import com.sparkwrapper.service.ExportService;
import com.sparkwrapper.service.QueryService;
import com.sparkwrapper.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.util.List;
import java.util.Map;

@Route(value = "query", layout = MainLayout.class)
@PageTitle("Query | Spark Wrapper")
public class QueryView extends VerticalLayout {

    private final QueryService queryService;
    private final ExportService exportService;
    
    private TextArea queryEditor;
    private Grid<Map<String, Object>> resultsGrid;
    private Div resultsInfo;
    private Grid<QueryHistory> historyGrid;
    private QueryService.QueryResult lastResult;

    public QueryView(QueryService queryService, ExportService exportService) {
        this.queryService = queryService;
        this.exportService = exportService;
        
        setSizeFull();
        setPadding(true);
        
        add(new H2("SQL Query"));
        
        createQueryEditor();
        createResultsSection();
        createHistorySection();
    }

    private void createQueryEditor() {
        H3 editorTitle = new H3("Query Editor");
        
        queryEditor = new TextArea();
        queryEditor.setWidthFull();
        queryEditor.setHeight("200px");
        queryEditor.setPlaceholder("Enter your SQL query here...\nExample: SELECT * FROM my_dataset WHERE column1 > 100");
        
        Button executeButton = new Button("Execute Query", event -> executeQuery());
        executeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        executeButton.addClickShortcut(com.vaadin.flow.component.Key.ENTER, 
                com.vaadin.flow.component.KeyModifier.CONTROL);
        
        Button clearButton = new Button("Clear", event -> queryEditor.clear());
        
        // Query templates
        ComboBox<String> templateCombo = new ComboBox<>("Quick Templates");
        templateCombo.setItems(
                "SELECT * FROM dataset_name",
                "SELECT * FROM dataset_name LIMIT 100",
                "SELECT column1, column2 FROM dataset_name WHERE column1 > value",
                "SELECT column1, COUNT(*) as count FROM dataset_name GROUP BY column1",
                "SELECT * FROM dataset1 JOIN dataset2 ON dataset1.id = dataset2.id"
        );
        templateCombo.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                queryEditor.setValue(event.getValue());
            }
        });
        
        HorizontalLayout buttonLayout = new HorizontalLayout(
                executeButton, clearButton, templateCombo);
        buttonLayout.setAlignItems(Alignment.END);
        
        add(editorTitle, queryEditor, buttonLayout);
    }

    private void createResultsSection() {
        H3 resultsTitle = new H3("Results");
        
        resultsInfo = new Div();
        resultsInfo.getStyle().set("margin-bottom", "10px");
        
        resultsGrid = new Grid<>();
        resultsGrid.setHeight("400px");
        resultsGrid.setWidthFull();
        
        Button exportCsvButton = new Button("Export CSV", event -> exportResults("csv"));
        exportCsvButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        exportCsvButton.setEnabled(false);
        
        Button exportJsonButton = new Button("Export JSON", event -> exportResults("json"));
        exportJsonButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        exportJsonButton.setEnabled(false);
        
        Button exportExcelButton = new Button("Export Excel", event -> exportResults("excel"));
        exportExcelButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        exportExcelButton.setEnabled(false);
        
        HorizontalLayout exportLayout = new HorizontalLayout(
                exportCsvButton, exportJsonButton, exportExcelButton);
        
        add(resultsTitle, resultsInfo, resultsGrid, exportLayout);
    }

    private void createHistorySection() {
        H3 historyTitle = new H3("Query History");
        
        historyGrid = new Grid<>(QueryHistory.class, false);
        historyGrid.setHeight("200px");
        historyGrid.setWidthFull();
        
        historyGrid.addColumn(QueryHistory::getQuery)
                .setHeader("Query")
                .setAutoWidth(true)
                .setResizable(true);
        historyGrid.addColumn(history -> history.isSuccess() ? "✓" : "✗")
                .setHeader("Status")
                .setAutoWidth(true);
        historyGrid.addColumn(QueryHistory::getResultCount)
                .setHeader("Rows")
                .setAutoWidth(true);
        historyGrid.addColumn(history -> history.getExecutionTime() + " ms")
                .setHeader("Time")
                .setAutoWidth(true);
        historyGrid.addColumn(history -> history.getExecutedAt().toString())
                .setHeader("Executed At")
                .setAutoWidth(true);
        
        historyGrid.addItemClickListener(event -> {
            queryEditor.setValue(event.getItem().getQuery());
        });
        
        Button clearHistoryButton = new Button("Clear History", 
                event -> clearHistory());
        clearHistoryButton.addThemeVariants(ButtonVariant.LUMO_SMALL);
        
        add(historyTitle, historyGrid, clearHistoryButton);
        
        refreshHistory();
    }

    private void executeQuery() {
        String sql = queryEditor.getValue();
        
        if (sql == null || sql.trim().isEmpty()) {
            showError("Please enter a query");
            return;
        }
        
        try {
            resultsInfo.setText("Executing query...");
            
            lastResult = queryService.executeQuery(sql);
            
            if (lastResult.isSuccess()) {
                displayResults(lastResult);
                showSuccess(String.format("Query executed successfully! Retrieved %d rows in %d ms",
                        lastResult.getRowCount(), lastResult.getExecutionTime()));
            } else {
                resultsGrid.setItems(List.of());
                resultsInfo.setText("Query failed");
                showError("Query failed: " + lastResult.getErrorMessage());
            }
            
            refreshHistory();
            
        } catch (Exception e) {
            showError("Failed to execute query: " + e.getMessage());
        }
    }

    private void displayResults(QueryService.QueryResult result) {
        List<Map<String, Object>> data = result.getData();
        
        if (data.isEmpty()) {
            resultsGrid.setItems(List.of());
            resultsInfo.setText("No results");
            return;
        }
        
        // Clear existing columns
        resultsGrid.removeAllColumns();
        
        // Add columns dynamically
        for (String columnName : result.getColumns()) {
            resultsGrid.addColumn(row -> row.get(columnName))
                    .setHeader(columnName)
                    .setAutoWidth(true)
                    .setResizable(true);
        }
        
        resultsGrid.setItems(data);
        resultsInfo.setText(String.format("Showing %d rows", data.size()));
        
        // Enable export buttons
        resultsGrid.getParent().ifPresent(parent -> {
            parent.getChildren()
                    .filter(component -> component instanceof HorizontalLayout)
                    .forEach(layout -> {
                        ((HorizontalLayout) layout).getChildren()
                                .filter(Button.class::isInstance)
                                .forEach(button -> ((Button) button).setEnabled(true));
                    });
        });
    }

    private void exportResults(String format) {
        if (lastResult == null || !lastResult.isSuccess() || lastResult.getData().isEmpty()) {
            showError("No results to export");
            return;
        }
        
        try {
            switch (format) {
                case "csv":
                    exportService.exportToCsv(
                            lastResult.getData(), lastResult.getColumns(), null);
                    break;
                case "json":
                    exportService.exportToJson(lastResult.getData(), null);
                    break;
                case "excel":
                    exportService.exportToExcel(
                            lastResult.getData(), lastResult.getColumns(), null);
                    break;
            }
            showSuccess("Data exported successfully to exports/ directory");
        } catch (Exception e) {
            showError("Export failed: " + e.getMessage());
        }
    }

    private void refreshHistory() {
        historyGrid.setItems(queryService.getQueryHistory());
    }

    private void clearHistory() {
        queryService.clearHistory();
        refreshHistory();
        showSuccess("Query history cleared");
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
