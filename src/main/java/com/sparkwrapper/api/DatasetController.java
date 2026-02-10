package com.sparkwrapper.api;

import com.sparkwrapper.model.DatasetInfo;
import com.sparkwrapper.service.DataFrameService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/datasets")
@RequiredArgsConstructor
public class DatasetController {

    private final DataFrameService dataFrameService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllDatasets() {
        try {
            List<DatasetInfo> datasets = dataFrameService.getAllDatasets();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("count", datasets.size());
            response.put("datasets", datasets);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{datasetName}")
    public ResponseEntity<Map<String, Object>> getDataset(@PathVariable String datasetName) {
        try {
            DatasetInfo dataset = dataFrameService.getDatasetInfo(datasetName);
            if (dataset == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "Dataset not found: " + datasetName);
                return ResponseEntity.notFound().build();
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("dataset", dataset);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{datasetName}/preview")
    public ResponseEntity<Map<String, Object>> previewDataset(
            @PathVariable String datasetName,
            @RequestParam(defaultValue = "20") int rows) {
        try {
            List<Map<String, Object>> preview = dataFrameService.getDataPreview(datasetName, rows);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("datasetName", datasetName);
            response.put("rowCount", preview.size());
            response.put("data", preview);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{datasetName}/schema")
    public ResponseEntity<Map<String, Object>> getSchema(@PathVariable String datasetName) {
        try {
            DatasetInfo dataset = dataFrameService.getDatasetInfo(datasetName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("datasetName", datasetName);
            response.put("schema", dataset.getSchema());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/{datasetName}")
    public ResponseEntity<Map<String, Object>> deleteDataset(@PathVariable String datasetName) {
        try {
            dataFrameService.removeDataset(datasetName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dataset deleted successfully");
            response.put("datasetName", datasetName);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PutMapping("/{oldName}/rename")
    public ResponseEntity<Map<String, Object>> renameDataset(
            @PathVariable String oldName,
            @RequestParam String newName) {
        try {
            dataFrameService.renameDataset(oldName, newName);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Dataset renamed successfully");
            response.put("oldName", oldName);
            response.put("newName", newName);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}
