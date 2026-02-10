package com.sparkwrapper.ui.views;

import com.sparkwrapper.service.DataFrameService;
import com.sparkwrapper.service.SparkSessionManager;
import com.sparkwrapper.ui.MainLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Dashboard | Spark Wrapper")
public class DashboardView extends VerticalLayout {

    private final SparkSessionManager sparkSessionManager;
    private final DataFrameService dataFrameService;

    public DashboardView(SparkSessionManager sparkSessionManager, 
                        DataFrameService dataFrameService) {
        this.sparkSessionManager = sparkSessionManager;
        this.dataFrameService = dataFrameService;
        
        setSizeFull();
        setPadding(true);
        
        add(new H2("Dashboard"));
        
        createSparkInfo();
        createDatasetSummary();
        createQuickActions();
    }

    private void createSparkInfo() {
        Div sparkInfo = new Div();
        sparkInfo.addClassName("spark-info-card");
        
        H2 title = new H2("Spark Session Information");
        
        Paragraph status = new Paragraph();
        if (sparkSessionManager.isActive()) {
            status.add(new Span("Status: ✓ Active"));
            status.getStyle().set("color", "green");
        } else {
            status.add(new Span("Status: ✗ Inactive"));
            status.getStyle().set("color", "red");
        }
        
        Paragraph version = new Paragraph("Spark Version: " + sparkSessionManager.getSparkVersion());
        Paragraph master = new Paragraph("Master: " + sparkSessionManager.getMasterUrl());
        
        sparkInfo.add(title, status, version, master);
        add(sparkInfo);
    }

    private void createDatasetSummary() {
        Div datasetSummary = new Div();
        datasetSummary.addClassName("dataset-summary-card");
        
        H2 title = new H2("Loaded Datasets");
        
        int datasetCount = dataFrameService.getAllDatasets().size();
        Paragraph count = new Paragraph("Total Datasets: " + datasetCount);
        count.getStyle().set("font-size", "24px");
        count.getStyle().set("font-weight", "bold");
        
        datasetSummary.add(title, count);
        add(datasetSummary);
    }

    private void createQuickActions() {
        Div quickActions = new Div();
        quickActions.addClassName("quick-actions-card");
        
        H2 title = new H2("Quick Actions");
        Paragraph info = new Paragraph(
                "Use the navigation menu to:\n" +
                "• Load new data files\n" +
                "• Manage existing datasets\n" +
                "• Execute SQL queries\n" +
                "• Visualize your data"
        );
        info.getStyle().set("white-space", "pre-line");
        
        quickActions.add(title, info);
        add(quickActions);
    }
}
