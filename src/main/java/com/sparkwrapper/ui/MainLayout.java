package com.sparkwrapper.ui;

import com.sparkwrapper.service.SparkSessionManager;
import com.sparkwrapper.ui.views.*;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.theme.lumo.LumoUtility;

public class MainLayout extends AppLayout {

    private final SparkSessionManager sparkSessionManager;
    private final Span statusBadge;

    public MainLayout(SparkSessionManager sparkSessionManager) {
        this.sparkSessionManager = sparkSessionManager;
        this.statusBadge = new Span();
        
        createHeader();
        createDrawer();
        updateSparkStatus();
    }

    private void createHeader() {
        H1 logo = new H1("Spark Wrapper");
        logo.addClassNames(
                LumoUtility.FontSize.LARGE,
                LumoUtility.Margin.MEDIUM
        );

        updateSparkStatus();
        
        HorizontalLayout header = new HorizontalLayout(
                new DrawerToggle(),
                logo,
                statusBadge
        );
        
        header.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.CENTER);
        header.expand(logo);
        header.setWidthFull();
        header.addClassNames(
                LumoUtility.Padding.Vertical.NONE,
                LumoUtility.Padding.Horizontal.MEDIUM
        );

        addToNavbar(header);
    }

    private void createDrawer() {
        VerticalLayout navigation = new VerticalLayout();
        
        Tabs tabs = new Tabs();
        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        tabs.add(
                createTab(VaadinIcon.DASHBOARD, "Dashboard", DashboardView.class),
                createTab(VaadinIcon.UPLOAD, "Load Data", FileUploadView.class),
                createTab(VaadinIcon.TABLE, "Datasets", DatasetManagementView.class),
                createTab(VaadinIcon.SEARCH, "Query", QueryView.class),
                createTab(VaadinIcon.TERMINAL, "Console", SparkConsoleView.class),
                createTab(VaadinIcon.CHART, "Visualize", VisualizationView.class)
        );
        
        navigation.add(tabs);
        addToDrawer(navigation);
    }

    private Tab createTab(VaadinIcon icon, String label, Class<? extends com.vaadin.flow.component.Component> navigationTarget) {
        Icon tabIcon = icon.create();
        RouterLink link = new RouterLink();
        link.add(tabIcon, new Span(label));
        link.setRoute(navigationTarget);
        link.setTabIndex(-1);
        
        return new Tab(link);
    }

    private void updateSparkStatus() {
        if (sparkSessionManager.isActive()) {
            statusBadge.setText("⚡ Spark Active");
            statusBadge.getElement().getThemeList().remove("badge error");
            statusBadge.getElement().getThemeList().add("badge success");
        } else {
            statusBadge.setText("⚠ Spark Inactive");
            statusBadge.getElement().getThemeList().remove("badge success");
            statusBadge.getElement().getThemeList().add("badge error");
        }
    }
}
