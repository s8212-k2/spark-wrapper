package com.sparkwrapper.api;

import com.sparkwrapper.service.SparkSessionManager;
import lombok.RequiredArgsConstructor;
import org.apache.spark.sql.SparkSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/spark")
@RequiredArgsConstructor
public class SparkController {

    private final SparkSessionManager sparkSessionManager;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getStatus() {
        try {
            SparkSession session = sparkSessionManager.getSparkSession();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("active", !session.sparkContext().isStopped());
            response.put("appName", session.sparkContext().appName());
            response.put("master", session.sparkContext().master());
            response.put("sparkVersion", session.version());
            response.put("applicationId", session.sparkContext().applicationId());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/restart")
    public ResponseEntity<Map<String, Object>> restart() {
        try {
            sparkSessionManager.restartSession();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Spark session restarted successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
