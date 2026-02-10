package com.sparkwrapper.service;

import com.sparkwrapper.model.QueryHistory;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class QueryService {

    private final SparkSessionManager sparkSessionManager;
    private final List<QueryHistory> queryHistory = new ArrayList<>();
    private static final int MAX_HISTORY_SIZE = 100;

    public QueryService(SparkSessionManager sparkSessionManager) {
        this.sparkSessionManager = sparkSessionManager;
    }

    public QueryResult executeQuery(String sql) {
        long startTime = System.currentTimeMillis();
        QueryHistory history = new QueryHistory();
        history.setQuery(sql);
        history.setExecutedAt(LocalDateTime.now());
        
        try {
            log.info("Executing SQL query: {}", sql);
            
            // Validate query
            validateQuery(sql);
            
            SparkSession spark = sparkSessionManager.getSparkSession();
            Dataset<Row> resultDf = spark.sql(sql);
            
            // Collect results
            List<Row> rows = resultDf.collectAsList();
            List<Map<String, Object>> results = convertRowsToMaps(rows, resultDf.columns());
            
            long executionTime = System.currentTimeMillis() - startTime;
            
            // Update history
            history.setSuccess(true);
            history.setResultCount(results.size());
            history.setExecutionTime(executionTime);
            addToHistory(history);
            
            log.info("Query executed successfully. Returned {} rows in {} ms", 
                    results.size(), executionTime);
            
            return new QueryResult(true, results, resultDf.columns(), 
                    null, executionTime, results.size());
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            log.error("Query execution failed", e);
            
            // Update history
            history.setSuccess(false);
            history.setErrorMessage(e.getMessage());
            history.setExecutionTime(executionTime);
            addToHistory(history);
            
            return new QueryResult(false, Collections.emptyList(), new String[0], 
                    e.getMessage(), executionTime, 0);
        }
    }

    private void validateQuery(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("Query cannot be empty");
        }
        
        String lowerSql = sql.toLowerCase().trim();
        
        // Prevent dangerous operations
        if (lowerSql.contains("drop table") || 
            lowerSql.contains("drop database") ||
            lowerSql.contains("truncate")) {
            throw new IllegalArgumentException("DROP and TRUNCATE operations are not allowed");
        }
    }

    public List<QueryHistory> getQueryHistory() {
        return new ArrayList<>(queryHistory);
    }

    public void clearHistory() {
        queryHistory.clear();
        log.info("Query history cleared");
    }

    private void addToHistory(QueryHistory history) {
        queryHistory.add(0, history);
        if (queryHistory.size() > MAX_HISTORY_SIZE) {
            queryHistory.remove(queryHistory.size() - 1);
        }
    }

    private List<Map<String, Object>> convertRowsToMaps(List<Row> rows, String[] columnNames) {
        return rows.stream()
                .map(row -> {
                    Map<String, Object> map = new LinkedHashMap<>();
                    for (int i = 0; i < columnNames.length; i++) {
                        map.put(columnNames[i], row.get(i));
                    }
                    return map;
                })
                .collect(Collectors.toList());
    }

    public static class QueryResult {
        private final boolean success;
        private final List<Map<String, Object>> data;
        private final String[] columns;
        private final String errorMessage;
        private final long executionTime;
        private final long rowCount;

        public QueryResult(boolean success, List<Map<String, Object>> data, 
                          String[] columns, String errorMessage, 
                          long executionTime, long rowCount) {
            this.success = success;
            this.data = data;
            this.columns = columns;
            this.errorMessage = errorMessage;
            this.executionTime = executionTime;
            this.rowCount = rowCount;
        }

        public boolean isSuccess() { return success; }
        public List<Map<String, Object>> getData() { return data; }
        public String[] getColumns() { return columns; }
        public String getErrorMessage() { return errorMessage; }
        public long getExecutionTime() { return executionTime; }
        public long getRowCount() { return rowCount; }
    }
}
