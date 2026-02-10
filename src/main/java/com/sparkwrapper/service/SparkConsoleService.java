package com.sparkwrapper.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class SparkConsoleService {

    private final SparkSessionManager sparkSessionManager;

    public ConsoleResult executeCommand(String command) {
        long startTime = System.currentTimeMillis();
        
        try {
            SparkSession spark = sparkSessionManager.getSparkSession();
            
            if (spark == null || !spark.sparkContext().isStopped()) {
                // For safety, recreate session if needed
                spark = sparkSessionManager.getSparkSession();
            }
            
            String trimmedCommand = command.trim();
            String output;
            
            // Handle different command types
            if (trimmedCommand.toUpperCase().startsWith("SHOW TABLES")) {
                output = executShowTables(spark);
            } else if (trimmedCommand.toUpperCase().startsWith("DESCRIBE ")) {
                String tableName = extractTableName(trimmedCommand, "DESCRIBE ");
                output = executeDescribe(spark, tableName);
            } else if (trimmedCommand.toUpperCase().startsWith("SHOW DATABASES")) {
                output = executeShowDatabases(spark);
            } else if (trimmedCommand.toUpperCase().contains("CREATE") && 
                       trimmedCommand.toUpperCase().contains("VIEW")) {
                output = executeCreateView(spark, trimmedCommand);
            } else {
                // Default: execute as SQL query
                output = executeSqlQuery(spark, trimmedCommand);
            }
            
            long executionTime = System.currentTimeMillis() - startTime;
            return new ConsoleResult(true, output, executionTime);
            
        } catch (Exception e) {
            log.error("Error executing console command", e);
            long executionTime = System.currentTimeMillis() - startTime;
            return new ConsoleResult(false, e.getMessage(), executionTime);
        }
    }

    private String executeSqlQuery(SparkSession spark, String query) {
        Dataset<Row> result = spark.sql(query);
        
        // Get schema
        StringBuilder output = new StringBuilder();
        
        // Check if it's a query that returns data
        if (query.trim().toUpperCase().startsWith("SELECT") || 
            query.trim().toUpperCase().startsWith("WITH")) {
            
            List<Row> rows = result.collectAsList();
            
            if (rows.isEmpty()) {
                return "Query executed successfully. No rows returned.";
            }
            
            // Get column names
            String[] columns = result.columns();
            
            // Calculate column widths
            int[] columnWidths = new int[columns.length];
            for (int i = 0; i < columns.length; i++) {
                columnWidths[i] = columns[i].length();
            }
            
            // Update widths based on data
            for (Row row : rows) {
                for (int i = 0; i < columns.length; i++) {
                    Object value = row.get(i);
                    String strValue = value == null ? "null" : value.toString();
                    columnWidths[i] = Math.max(columnWidths[i], strValue.length());
                }
            }
            
            // Limit column width to 30 characters
            for (int i = 0; i < columnWidths.length; i++) {
                columnWidths[i] = Math.min(columnWidths[i], 30);
            }
            
            // Build header separator
            output.append("+");
            for (int width : columnWidths) {
                output.append("-".repeat(width + 2)).append("+");
            }
            output.append("\n");
            
            // Build header
            output.append("|");
            for (int i = 0; i < columns.length; i++) {
                output.append(" ").append(padRight(columns[i], columnWidths[i])).append(" |");
            }
            output.append("\n");
            
            // Header separator
            output.append("+");
            for (int width : columnWidths) {
                output.append("=".repeat(width + 2)).append("+");
            }
            output.append("\n");
            
            // Build rows (limit to 100 rows for display)
            int displayRows = Math.min(rows.size(), 100);
            for (int r = 0; r < displayRows; r++) {
                Row row = rows.get(r);
                output.append("|");
                for (int i = 0; i < columns.length; i++) {
                    Object value = row.get(i);
                    String strValue = value == null ? "null" : value.toString();
                    if (strValue.length() > 30) {
                        strValue = strValue.substring(0, 27) + "...";
                    }
                    output.append(" ").append(padRight(strValue, columnWidths[i])).append(" |");
                }
                output.append("\n");
            }
            
            // Footer separator
            output.append("+");
            for (int width : columnWidths) {
                output.append("-".repeat(width + 2)).append("+");
            }
            output.append("\n");
            
            if (rows.size() > displayRows) {
                output.append(String.format("Showing %d of %d rows\n", displayRows, rows.size()));
            } else {
                output.append(String.format("%d row(s) returned\n", rows.size()));
            }
            
        } else {
            // For non-SELECT queries (INSERT, UPDATE, etc.)
            return "Command executed successfully.";
        }
        
        return output.toString();
    }

    private String executShowTables(SparkSession spark) {
        Dataset<Row> tables = spark.sql("SHOW TABLES");
        List<Row> tableList = tables.collectAsList();
        
        if (tableList.isEmpty()) {
            return "No tables found.";
        }
        
        StringBuilder output = new StringBuilder();
        output.append("+----------------------------------------+\n");
        output.append("| Tables                                 |\n");
        output.append("+========================================+\n");
        
        for (Row row : tableList) {
            String tableName = row.getString(1); // Table name is in second column
            output.append("| ").append(padRight(tableName, 38)).append(" |\n");
        }
        
        output.append("+----------------------------------------+\n");
        output.append(String.format("%d table(s) found\n", tableList.size()));
        
        return output.toString();
    }

    private String executeDescribe(SparkSession spark, String tableName) {
        Dataset<Row> description = spark.sql("DESCRIBE " + tableName);
        List<Row> columns = description.collectAsList();
        
        StringBuilder output = new StringBuilder();
        output.append("Table: ").append(tableName).append("\n\n");
        output.append("+------------------------------+------------------------------+\n");
        output.append("| Column Name                  | Data Type                    |\n");
        output.append("+==============================+==============================+\n");
        
        for (Row row : columns) {
            String colName = row.getString(0);
            String dataType = row.getString(1);
            output.append("| ").append(padRight(colName, 28))
                  .append(" | ").append(padRight(dataType, 28))
                  .append(" |\n");
        }
        
        output.append("+------------------------------+------------------------------+\n");
        output.append(String.format("%d column(s)\n", columns.size()));
        
        return output.toString();
    }

    private String executeShowDatabases(SparkSession spark) {
        Dataset<Row> databases = spark.sql("SHOW DATABASES");
        List<Row> dbList = databases.collectAsList();
        
        StringBuilder output = new StringBuilder();
        output.append("Databases:\n");
        for (Row row : dbList) {
            output.append("  - ").append(row.getString(0)).append("\n");
        }
        
        return output.toString();
    }

    private String executeCreateView(SparkSession spark, String command) {
        spark.sql(command);
        
        // Extract view name
        String upperCommand = command.toUpperCase();
        int viewIndex = upperCommand.indexOf("VIEW");
        if (viewIndex > 0) {
            String afterView = command.substring(viewIndex + 4).trim();
            String viewName = afterView.split("\\s+")[0];
            return "Temporary view '" + viewName + "' created successfully.";
        }
        
        return "View created successfully.";
    }

    private String extractTableName(String command, String prefix) {
        String remaining = command.substring(prefix.length()).trim();
        return remaining.split("\\s+")[0];
    }

    private String padRight(String s, int n) {
        if (s.length() >= n) {
            return s.substring(0, n);
        }
        return s + " ".repeat(n - s.length());
    }

    @Getter
    public static class ConsoleResult {
        private final boolean success;
        private final String output;
        private final long executionTime;

        public ConsoleResult(boolean success, String output, long executionTime) {
            this.success = success;
            this.output = output;
            this.executionTime = executionTime;
        }
    }
}
