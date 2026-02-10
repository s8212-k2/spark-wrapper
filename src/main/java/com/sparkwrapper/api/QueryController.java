package com.sparkwrapper.api;

import com.sparkwrapper.service.QueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/queries")
@RequiredArgsConstructor
public class QueryController {

    private final QueryService queryService;

    @PostMapping("/execute")
    public ResponseEntity<Map<String, Object>> executeQuery(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            if (query == null || query.trim().isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Query cannot be empty");
                return ResponseEntity.badRequest().body(response);
            }

            QueryService.QueryResult result = queryService.executeQuery(query);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result.isSuccess());
            response.put("query", query);
            response.put("rowCount", result.getRowCount());
            response.put("executionTimeMs", result.getExecutionTime());
            response.put("data", result.getData());
            
            if (!result.isSuccess()) {
                response.put("error", result.getErrorMessage());
            }
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateQuery(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            if (query == null || query.trim().isEmpty()) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("valid", false);
                response.put("message", "Query cannot be empty");
                return ResponseEntity.ok(response);
            }

            boolean isValid = true;
            String message = "Query is valid";
            try {
                String lowerSql = query.toLowerCase().trim();
                if (lowerSql.contains("drop table") || 
                    lowerSql.contains("drop database") ||
                    lowerSql.contains("truncate")) {
                    isValid = false;
                    message = "DROP and TRUNCATE operations are not allowed";
                }
            } catch (Exception e) {
                isValid = false;
                message = e.getMessage();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("valid", isValid);
            response.put("message", message);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("valid", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/history")
    public ResponseEntity<Map<String, Object>> getQueryHistory() {
        try {
            List<com.sparkwrapper.model.QueryHistory> history = queryService.getQueryHistory();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", history.size());
            response.put("queries", history);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
