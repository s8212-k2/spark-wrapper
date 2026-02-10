package com.sparkwrapper.ui.views;

import com.sparkwrapper.model.DatasetInfo;
import com.sparkwrapper.service.DataFrameService;
import com.sparkwrapper.service.QueryService;
import com.sparkwrapper.ui.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.IFrame;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.apache.spark.sql.Row;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Route(value = "visualize", layout = MainLayout.class)
@PageTitle("Visualize | Spark Wrapper")
public class VisualizationView extends VerticalLayout {

    private final DataFrameService dataFrameService;
    private final QueryService queryService;
    private final ComboBox<String> datasetCombo;
    private final ComboBox<String> chartTypeCombo;
    private final TextArea queryArea;
    private final Div chartContainer;
    private final Div statsContainer;

    public VisualizationView(DataFrameService dataFrameService, QueryService queryService) {
        this.dataFrameService = dataFrameService;
        this.queryService = queryService;
        
        setSizeFull();
        setPadding(true);
        
        add(new H2("Data Visualization"));
        
        // Dataset selector
        datasetCombo = new ComboBox<>("Select Dataset");
        datasetCombo.setWidthFull();
        datasetCombo.setPlaceholder("Choose a dataset...");
        refreshDatasets();
        
        // Chart type selector
        chartTypeCombo = new ComboBox<>("Chart Type");
        chartTypeCombo.setItems("Bar Chart", "Line Chart", "Pie Chart", "Statistics Summary");
        chartTypeCombo.setValue("Bar Chart");
        chartTypeCombo.setWidthFull();
        
        HorizontalLayout selectionLayout = new HorizontalLayout(datasetCombo, chartTypeCombo);
        selectionLayout.setWidthFull();
        
        // Query area
        queryArea = new TextArea("SQL Query (Optional)");
        queryArea.setPlaceholder("SELECT column1, column2 FROM dataset...\nLeave empty to visualize entire dataset");
        queryArea.setWidthFull();
        queryArea.setHeight("100px");
        
        // Buttons
        Button visualizeButton = new Button("Generate Visualization");
        visualizeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        visualizeButton.addClickListener(e -> generateVisualization());
        
        Button refreshButton = new Button("Refresh Datasets");
        refreshButton.addClickListener(e -> refreshDatasets());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(visualizeButton, refreshButton);
        
        // Stats container
        statsContainer = new Div();
        statsContainer.setWidthFull();
        
        // Chart container
        chartContainer = new Div();
        chartContainer.setWidthFull();
        chartContainer.getStyle()
            .set("border", "1px solid #e0e0e0")
            .set("border-radius", "8px")
            .set("padding", "20px")
            .set("background-color", "#ffffff")
            .set("min-height", "400px");
        
        add(selectionLayout, queryArea, buttonLayout, statsContainer, new H3("Visualization"), chartContainer);
    }

    private void refreshDatasets() {
        List<String> datasets = dataFrameService.getAllDatasets().stream()
                .map(DatasetInfo::getName)
                .collect(Collectors.toList());
        datasetCombo.setItems(datasets);
        if (!datasets.isEmpty() && datasetCombo.getValue() == null) {
            datasetCombo.setValue(datasets.get(0));
        }
    }

    private void generateVisualization() {
        String dataset = datasetCombo.getValue();
        String chartType = chartTypeCombo.getValue();
        
        if (dataset == null || dataset.isEmpty()) {
            showError("Please select a dataset");
            return;
        }
        
        try {
            // Get data
            String query = queryArea.getValue();
            if (query == null || query.trim().isEmpty()) {
                query = String.format("SELECT * FROM %s LIMIT 100", dataset);
            }
            
            QueryService.QueryResult result = queryService.executeQuery(query);
            
            if (!result.isSuccess()) {
                showError("Query failed: " + result.getErrorMessage());
                return;
            }
            
            List<Map<String, Object>> data = result.getData();
            
            if (data.isEmpty()) {
                showError("No data returned from query");
                return;
            }
            
            // Generate statistics
            generateStatistics(data);
            
            // Generate chart based on type
            switch (chartType) {
                case "Bar Chart":
                    generateBarChart(data);
                    break;
                case "Line Chart":
                    generateLineChart(data);
                    break;
                case "Pie Chart":
                    generatePieChart(data);
                    break;
                case "Statistics Summary":
                    generateStatisticsSummary(data);
                    break;
            }
            
            showSuccess("Visualization generated successfully!");
            
        } catch (Exception e) {
            showError("Error generating visualization: " + e.getMessage());
        }
    }

    private void generateStatistics(List<Map<String, Object>> data) {
        statsContainer.removeAll();
        
        if (data.isEmpty()) {
            return;
        }
        
        VerticalLayout statsLayout = new VerticalLayout();
        statsLayout.setPadding(false);
        statsLayout.getStyle()
            .set("background-color", "#f5f5f5")
            .set("border-radius", "8px")
            .set("padding", "15px")
            .set("margin-top", "10px");
        
        H3 statsTitle = new H3("Quick Statistics");
        statsTitle.getStyle().set("margin-top", "0");
        
        Div statsInfo = new Div();
        statsInfo.getStyle().set("font-family", "monospace");
        
        StringBuilder stats = new StringBuilder();
        stats.append("📊 Rows: ").append(data.size()).append("\n");
        stats.append("📋 Columns: ").append(data.get(0).keySet().size()).append("\n");
        stats.append("🔑 Fields: ").append(String.join(", ", data.get(0).keySet()));
        
        statsInfo.setText(stats.toString());
        statsInfo.getStyle().set("white-space", "pre-wrap");
        
        statsLayout.add(statsTitle, statsInfo);
        statsContainer.add(statsLayout);
    }

    private void generateBarChart(List<Map<String, Object>> data) {
        chartContainer.removeAll();
        
        if (data.isEmpty()) {
            chartContainer.add(new Div("No data to visualize"));
            return;
        }
        
        // Get first two columns for X and Y axis
        List<String> columns = List.copyOf(data.get(0).keySet());
        if (columns.size() < 2) {
            chartContainer.add(new Div("Need at least 2 columns for bar chart"));
            return;
        }
        
        String xColumn = columns.get(0);
        String yColumn = columns.get(1);
        
        // Create ASCII bar chart
        Div chartDiv = new Div();
        chartDiv.getStyle()
            .set("font-family", "monospace")
            .set("font-size", "12px")
            .set("white-space", "pre")
            .set("overflow-x", "auto");
        
        StringBuilder chart = new StringBuilder();
        chart.append(String.format("Bar Chart: %s vs %s\n\n", xColumn, yColumn));
        
        // Find max value for scaling
        double maxValue = data.stream()
            .map(row -> row.get(yColumn))
            .filter(val -> val instanceof Number)
            .mapToDouble(val -> ((Number) val).doubleValue())
            .max()
            .orElse(100.0);
        
        int maxBarLength = 50;
        
        for (Map<String, Object> row : data) {
            Object xVal = row.get(xColumn);
            Object yVal = row.get(yColumn);
            
            if (yVal instanceof Number) {
                double value = ((Number) yVal).doubleValue();
                int barLength = (int) ((value / maxValue) * maxBarLength);
                
                String label = String.format("%-20s", xVal.toString().substring(0, Math.min(20, xVal.toString().length())));
                String bar = "█".repeat(Math.max(0, barLength));
                String valueStr = String.format("%.2f", value);
                
                chart.append(String.format("%s | %s %s\n", label, bar, valueStr));
            }
        }
        
        chartDiv.setText(chart.toString());
        chartContainer.add(chartDiv);
    }

    private void generateLineChart(List<Map<String, Object>> data) {
        chartContainer.removeAll();
        
        if (data.isEmpty()) {
            chartContainer.add(new Div("No data to visualize"));
            return;
        }
        
        List<String> columns = List.copyOf(data.get(0).keySet());
        if (columns.size() < 2) {
            chartContainer.add(new Div("Need at least 2 columns for line chart"));
            return;
        }
        
        String xColumn = columns.get(0);
        String yColumn = columns.get(1);
        
        Div chartDiv = new Div();
        chartDiv.getStyle()
            .set("font-family", "monospace")
            .set("font-size", "12px")
            .set("white-space", "pre")
            .set("overflow-x", "auto");
        
        StringBuilder chart = new StringBuilder();
        chart.append(String.format("Line Chart: %s vs %s\n\n", xColumn, yColumn));
        
        // Create a simple line representation
        for (int i = 0; i < data.size(); i++) {
            Map<String, Object> row = data.get(i);
            Object xVal = row.get(xColumn);
            Object yVal = row.get(yColumn);
            
            if (yVal instanceof Number) {
                String connector = i < data.size() - 1 ? "──●" : "  ●";
                chart.append(String.format("%s: %.2f %s\n", 
                    xVal.toString().substring(0, Math.min(15, xVal.toString().length())),
                    ((Number) yVal).doubleValue(),
                    connector));
            }
        }
        
        chartDiv.setText(chart.toString());
        chartContainer.add(chartDiv);
    }

    private void generatePieChart(List<Map<String, Object>> data) {
        chartContainer.removeAll();
        
        if (data.isEmpty()) {
            chartContainer.add(new Div("No data to visualize"));
            return;
        }
        
        List<String> columns = List.copyOf(data.get(0).keySet());
        if (columns.size() < 2) {
            chartContainer.add(new Div("Need at least 2 columns for pie chart"));
            return;
        }
        
        String labelColumn = columns.get(0);
        String valueColumn = columns.get(1);
        
        Div chartDiv = new Div();
        chartDiv.getStyle()
            .set("font-family", "monospace")
            .set("font-size", "12px")
            .set("white-space", "pre");
        
        StringBuilder chart = new StringBuilder();
        chart.append(String.format("Pie Chart: %s distribution\n\n", labelColumn));
        
        // Calculate total
        double total = data.stream()
            .map(row -> row.get(valueColumn))
            .filter(val -> val instanceof Number)
            .mapToDouble(val -> ((Number) val).doubleValue())
            .sum();
        
        chart.append("     ╭─────────────────╮\n");
        
        for (Map<String, Object> row : data) {
            Object label = row.get(labelColumn);
            Object value = row.get(valueColumn);
            
            if (value instanceof Number) {
                double val = ((Number) value).doubleValue();
                double percentage = (val / total) * 100;
                int blocks = (int) (percentage / 5);
                
                String labelStr = String.format("%-15s", label.toString().substring(0, Math.min(15, label.toString().length())));
                String bar = "█".repeat(Math.max(0, blocks));
                
                chart.append(String.format("     │ %s %s %.1f%%\n", labelStr, bar, percentage));
            }
        }
        
        chart.append("     ╰─────────────────╯\n");
        
        chartDiv.setText(chart.toString());
        chartContainer.add(chartDiv);
    }

    private void generateStatisticsSummary(List<Map<String, Object>> data) {
        chartContainer.removeAll();
        
        if (data.isEmpty()) {
            chartContainer.add(new Div("No data to analyze"));
            return;
        }
        
        Div statsDiv = new Div();
        statsDiv.getStyle()
            .set("font-family", "monospace")
            .set("font-size", "13px")
            .set("white-space", "pre-wrap");
        
        StringBuilder stats = new StringBuilder();
        stats.append("═══════════════════════════════════════════\n");
        stats.append("           STATISTICAL SUMMARY\n");
        stats.append("═══════════════════════════════════════════\n\n");
        
        stats.append("Dataset Overview:\n");
        stats.append("─────────────────────────────────────────\n");
        stats.append(String.format("  Total Rows: %d\n", data.size()));
        stats.append(String.format("  Total Columns: %d\n\n", data.get(0).keySet().size()));
        
        // Analyze each column
        for (String column : data.get(0).keySet()) {
            stats.append(String.format("\nColumn: %s\n", column));
            stats.append("─────────────────────────────────────────\n");
            
            List<Object> values = data.stream()
                .map(row -> row.get(column))
                .filter(val -> val != null)
                .collect(Collectors.toList());
            
            if (values.isEmpty()) {
                stats.append("  No non-null values\n");
                continue;
            }
            
            // Check if numeric
            boolean isNumeric = values.get(0) instanceof Number;
            
            if (isNumeric) {
                List<Double> numValues = values.stream()
                    .map(v -> ((Number) v).doubleValue())
                    .collect(Collectors.toList());
                
                double min = numValues.stream().mapToDouble(v -> v).min().orElse(0);
                double max = numValues.stream().mapToDouble(v -> v).max().orElse(0);
                double avg = numValues.stream().mapToDouble(v -> v).average().orElse(0);
                double sum = numValues.stream().mapToDouble(v -> v).sum();
                
                stats.append(String.format("  Type: Numeric\n"));
                stats.append(String.format("  Count: %d\n", numValues.size()));
                stats.append(String.format("  Min: %.2f\n", min));
                stats.append(String.format("  Max: %.2f\n", max));
                stats.append(String.format("  Average: %.2f\n", avg));
                stats.append(String.format("  Sum: %.2f\n", sum));
            } else {
                long distinct = values.stream().distinct().count();
                stats.append(String.format("  Type: Text/Other\n"));
                stats.append(String.format("  Count: %d\n", values.size()));
                stats.append(String.format("  Distinct: %d\n", distinct));
            }
        }
        
        stats.append("\n═══════════════════════════════════════════\n");
        
        statsDiv.setText(stats.toString());
        chartContainer.add(statsDiv);
    }

    private void showSuccess(String message) {
        Notification notification = Notification.show(message, 3000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void showError(String message) {
        Notification notification = Notification.show(message, 5000, Notification.Position.MIDDLE);
        notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}
