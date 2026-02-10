package com.sparkwrapper.service;

import com.sparkwrapper.config.SparkConfig;
import com.sparkwrapper.model.DatasetInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.apache.spark.sql.types.StructField;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DataFrameService {

    private final SparkSessionManager sparkSessionManager;
    private final SparkConfig sparkConfig;
    private final Map<String, Dataset<Row>> dataframes = new ConcurrentHashMap<>();
    private final Map<String, DatasetInfo> datasetInfoMap = new ConcurrentHashMap<>();

    public DataFrameService(SparkSessionManager sparkSessionManager, SparkConfig sparkConfig) {
        this.sparkSessionManager = sparkSessionManager;
        this.sparkConfig = sparkConfig;
    }

    public DatasetInfo loadFile(String filePath, String format, String datasetName) {
        try {
            log.info("Loading file: {} with format: {}", filePath, format);
            SparkSession spark = sparkSessionManager.getSparkSession();
            
            Dataset<Row> df;
            switch (format.toLowerCase()) {
                case "csv":
                    df = spark.read()
                            .option("header", "true")
                            .option("inferSchema", "true")
                            .csv(filePath);
                    break;
                case "json":
                    df = spark.read()
                            .option("multiline", "true")
                            .json(filePath);
                    break;
                case "parquet":
                    df = spark.read().parquet(filePath);
                    break;
                case "orc":
                    df = spark.read().orc(filePath);
                    break;
                case "text":
                    df = spark.read().text(filePath);
                    break;
                default:
                    throw new IllegalArgumentException("Unsupported format: " + format);
            }

            // Cache the dataframe for better performance
            df.cache();
            
            // Store dataframe
            dataframes.put(datasetName, df);
            
            // Create temporary view
            df.createOrReplaceTempView(datasetName);
            
            // Create dataset info
            DatasetInfo info = createDatasetInfo(df, filePath, format, datasetName);
            datasetInfoMap.put(datasetName, info);
            
            log.info("Successfully loaded dataset: {} with {} rows and {} columns", 
                    datasetName, info.getRowCount(), info.getColumnCount());
            
            return info;
        } catch (Exception e) {
            log.error("Failed to load file: {}", filePath, e);
            throw new RuntimeException("Failed to load file: " + e.getMessage(), e);
        }
    }

    public List<Map<String, Object>> getDataPreview(String datasetName, int limit) {
        Dataset<Row> df = dataframes.get(datasetName);
        if (df == null) {
            throw new IllegalArgumentException("Dataset not found: " + datasetName);
        }
        
        return convertRowsToMaps(df.limit(limit).collectAsList());
    }

    public List<Map<String, Object>> getDataPage(String datasetName, int page, int pageSize) {
        Dataset<Row> df = dataframes.get(datasetName);
        if (df == null) {
            throw new IllegalArgumentException("Dataset not found: " + datasetName);
        }
        
        int offset = page * pageSize;
        List<Row> rows = df.collectAsList();
        int toIndex = Math.min(offset + pageSize, rows.size());
        
        if (offset >= rows.size()) {
            return Collections.emptyList();
        }
        
        return convertRowsToMaps(rows.subList(offset, toIndex));
    }

    public DatasetInfo getDatasetInfo(String datasetName) {
        return datasetInfoMap.get(datasetName);
    }

    public List<DatasetInfo> getAllDatasets() {
        return new ArrayList<>(datasetInfoMap.values());
    }

    public void removeDataset(String datasetName) {
        Dataset<Row> df = dataframes.remove(datasetName);
        if (df != null) {
            df.unpersist();
        }
        datasetInfoMap.remove(datasetName);
        
        try {
            sparkSessionManager.getSparkSession().catalog().dropTempView(datasetName);
        } catch (Exception e) {
            log.warn("Failed to drop temp view: {}", datasetName, e);
        }
        
        log.info("Removed dataset: {}", datasetName);
    }

    public void renameDataset(String oldName, String newName) {
        Dataset<Row> df = dataframes.remove(oldName);
        DatasetInfo info = datasetInfoMap.remove(oldName);
        
        if (df == null || info == null) {
            throw new IllegalArgumentException("Dataset not found: " + oldName);
        }
        
        dataframes.put(newName, df);
        info.setName(newName);
        datasetInfoMap.put(newName, info);
        
        df.createOrReplaceTempView(newName);
        
        try {
            sparkSessionManager.getSparkSession().catalog().dropTempView(oldName);
        } catch (Exception e) {
            log.warn("Failed to drop old temp view: {}", oldName, e);
        }
        
        log.info("Renamed dataset from {} to {}", oldName, newName);
    }

    public Dataset<Row> getDataFrame(String datasetName) {
        return dataframes.get(datasetName);
    }

    private DatasetInfo createDatasetInfo(Dataset<Row> df, String path, String format, String name) {
        DatasetInfo info = new DatasetInfo();
        info.setName(name);
        info.setPath(path);
        info.setFormat(format);
        info.setRowCount(df.count());
        info.setColumnCount(df.columns().length);
        info.setLoadedAt(LocalDateTime.now());
        
        // Calculate file size
        File file = new File(path);
        info.setSizeInBytes(file.exists() ? file.length() : 0);
        
        // Extract schema
        List<DatasetInfo.ColumnInfo> schema = Arrays.stream(df.schema().fields())
                .map(field -> new DatasetInfo.ColumnInfo(
                        field.name(),
                        field.dataType().simpleString(),
                        field.nullable()
                ))
                .collect(Collectors.toList());
        info.setSchema(schema);
        
        return info;
    }

    private List<Map<String, Object>> convertRowsToMaps(List<Row> rows) {
        if (rows.isEmpty()) {
            return Collections.emptyList();
        }
        
        String[] columnNames = rows.get(0).schema().fieldNames();
        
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
}
