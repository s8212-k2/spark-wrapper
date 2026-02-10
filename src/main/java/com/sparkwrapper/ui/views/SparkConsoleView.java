package com.sparkwrapper.ui.views;

import com.sparkwrapper.service.SparkConsoleService;
import com.sparkwrapper.ui.MainLayout;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.KeyModifier;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Route(value = "console", layout = MainLayout.class)
@PageTitle("Spark Console | Spark Wrapper")
public class SparkConsoleView extends VerticalLayout {

    private final SparkConsoleService consoleService;
    private final TextArea commandInput;
    private final Div outputArea;
    private final List<String> commandHistory;
    private int historyIndex = -1;

    public SparkConsoleView(SparkConsoleService consoleService) {
        this.consoleService = consoleService;
        this.commandHistory = new ArrayList<>();
        
        setSizeFull();
        setPadding(true);
        
        add(new H2("Spark Console"));
        
        // Help text
        Paragraph helpText = new Paragraph(
            "Execute Spark SQL commands and DataFrame operations. " +
            "Use Ctrl+Enter to execute. Commands: df.show(), createTempView(), SQL queries, etc."
        );
        helpText.getStyle()
            .set("color", "var(--lumo-secondary-text-color)")
            .set("font-size", "var(--lumo-font-size-s)");
        add(helpText);
        
        // Command input area (initialize before using it)
        commandInput = new TextArea("Command");
        commandInput.setPlaceholder("Enter Spark SQL or DataFrame commands...");
        commandInput.setValue("SELECT * FROM dataset_name LIMIT 10");
        commandInput.setWidthFull();
        commandInput.setHeight("150px");
        commandInput.getStyle()
            .set("font-family", "monospace")
            .set("font-size", "14px");
        
        // Command type selector
        ComboBox<String> commandType = new ComboBox<>("Command Type");
        commandType.setItems("SQL Query", "DataFrame Operation", "Create View", "Show Tables", "Describe Table");
        commandType.setValue("SQL Query");
        commandType.setWidthFull();
        
        // Command templates
        commandType.addValueChangeListener(event -> {
            String type = event.getValue();
            switch (type) {
                case "SQL Query":
                    commandInput.setValue("SELECT * FROM dataset_name LIMIT 10");
                    break;
                case "DataFrame Operation":
                    commandInput.setValue("df.select(\"column1\", \"column2\").show()");
                    break;
                case "Create View":
                    commandInput.setValue("CREATE OR REPLACE TEMP VIEW view_name AS SELECT * FROM dataset_name");
                    break;
                case "Show Tables":
                    commandInput.setValue("SHOW TABLES");
                    break;
                case "Describe Table":
                    commandInput.setValue("DESCRIBE dataset_name");
                    break;
            }
        });
        
        // Keyboard shortcuts
        commandInput.addKeyDownListener(Key.ENTER, event -> {
            if (event.getModifiers().contains(KeyModifier.CONTROL) || 
                event.getModifiers().contains(KeyModifier.META)) {
                executeCommand();
            }
        });
        
        commandInput.addKeyDownListener(Key.ARROW_UP, event -> {
            if (event.getModifiers().contains(KeyModifier.CONTROL)) {
                navigateHistory(-1);
            }
        });
        
        commandInput.addKeyDownListener(Key.ARROW_DOWN, event -> {
            if (event.getModifiers().contains(KeyModifier.CONTROL)) {
                navigateHistory(1);
            }
        });
        
        // Buttons
        Button executeButton = new Button("Execute", VaadinIcon.PLAY.create());
        executeButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        executeButton.addClickListener(e -> executeCommand());
        executeButton.addClickShortcut(Key.ENTER, KeyModifier.CONTROL);
        
        Button clearButton = new Button("Clear Output", VaadinIcon.TRASH.create());
        clearButton.addClickListener(e -> clearOutput());
        
        Button examplesButton = new Button("Examples", VaadinIcon.BOOK.create());
        examplesButton.addClickListener(e -> showExamples());
        
        HorizontalLayout buttonLayout = new HorizontalLayout(
            executeButton, clearButton, examplesButton
        );
        buttonLayout.setWidthFull();
        
        // Output area
        outputArea = new Div();
        outputArea.getStyle()
            .set("background-color", "#1e1e1e")
            .set("color", "#d4d4d4")
            .set("padding", "15px")
            .set("border-radius", "5px")
            .set("overflow-y", "auto")
            .set("font-family", "monospace")
            .set("font-size", "13px")
            .set("white-space", "pre-wrap")
            .set("height", "500px");
        
        addWelcomeMessage();
        
        add(commandType, commandInput, buttonLayout, outputArea);
        
        // Auto-expand
        setFlexGrow(1, outputArea);
    }

    private void executeCommand() {
        String command = commandInput.getValue().trim();
        if (command.isEmpty()) {
            return;
        }
        
        // Add to history
        commandHistory.add(command);
        historyIndex = commandHistory.size();
        
        // Show command in output
        appendOutput("spark> " + command, "#569cd6");
        
        try {
            // Execute command
            SparkConsoleService.ConsoleResult result = consoleService.executeCommand(command);
            
            if (result.isSuccess()) {
                appendOutput(result.getOutput(), "#4ec9b0");
                if (result.getExecutionTime() > 0) {
                    appendOutput(
                        String.format("Time taken: %d ms", result.getExecutionTime()),
                        "#808080"
                    );
                }
            } else {
                appendOutput("ERROR: " + result.getOutput(), "#f48771");
            }
            
        } catch (Exception e) {
            appendOutput("ERROR: " + e.getMessage(), "#f48771");
        }
        
        appendOutput("", "#d4d4d4"); // Empty line
    }

    private void navigateHistory(int direction) {
        if (commandHistory.isEmpty()) {
            return;
        }
        
        historyIndex += direction;
        historyIndex = Math.max(0, Math.min(historyIndex, commandHistory.size()));
        
        if (historyIndex < commandHistory.size()) {
            commandInput.setValue(commandHistory.get(historyIndex));
        } else {
            commandInput.clear();
        }
    }

    private void addWelcomeMessage() {
        String welcome = """
            ╔═══════════════════════════════════════════════════════════╗
            ║           Spark Console - Interactive Shell              ║
            ╚═══════════════════════════════════════════════════════════╝
            
            Welcome to Spark Console! Execute Spark SQL and DataFrame operations.
            
            Quick Commands:
            - SHOW TABLES                    : List all tables/datasets
            - SELECT * FROM table LIMIT 10   : Query data
            - DESCRIBE table                 : Show table schema
            - CREATE TEMP VIEW ...           : Create temporary view
            
            Keyboard Shortcuts:
            - Ctrl+Enter    : Execute command
            - Ctrl+Up/Down  : Navigate command history
            
            Ready to execute commands...
            """;
        
        appendOutput(welcome, "#4ec9b0");
    }

    private void showExamples() {
        String examples = """
            
            ═══════════════════════════════════════════════════════════
            EXAMPLE COMMANDS
            ═══════════════════════════════════════════════════════════
            
            1. List all tables:
               SHOW TABLES
            
            2. Query data:
               SELECT * FROM employees WHERE salary > 80000
            
            3. Aggregation:
               SELECT dept, AVG(salary) as avg_sal FROM employees GROUP BY dept
            
            4. Create temporary view:
               CREATE TEMP VIEW high_earners AS 
               SELECT * FROM employees WHERE salary > 100000
            
            5. Describe table structure:
               DESCRIBE employees
            
            6. Join tables:
               SELECT e.name, d.dept_name 
               FROM employees e 
               JOIN departments d ON e.dept_id = d.id
            
            7. Count records:
               SELECT COUNT(*) as total FROM employees
            
            8. Show columns:
               SELECT * FROM employees LIMIT 0
            
            ═══════════════════════════════════════════════════════════
            """;
        
        appendOutput(examples, "#ce9178");
    }

    private void clearOutput() {
        outputArea.removeAll();
        addWelcomeMessage();
    }

    private void appendOutput(String text, String color) {
        Div line = new Div();
        line.setText(text);
        line.getStyle()
            .set("color", color)
            .set("margin", "2px 0")
            .set("white-space", "pre-wrap")
            .set("word-break", "break-word");
        outputArea.add(line);
        
        // Auto-scroll to bottom
        line.getElement().executeJs("this.scrollIntoView({behavior: 'smooth', block: 'end'});");
    }
}
