package com.sparkwrapper.service;

import com.sparkwrapper.config.SparkConfig;
import lombok.extern.slf4j.Slf4j;
import org.apache.spark.sql.SparkSession;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
@Slf4j
public class SparkSessionManager {

    private final SparkConfig sparkConfig;
    private SparkSession sparkSession;

    public SparkSessionManager(SparkConfig sparkConfig) {
        this.sparkConfig = sparkConfig;
    }

    @PostConstruct
    public void initializeSparkSession() {
        try {
            log.info("Initializing Spark Session...");
            sparkSession = SparkSession.builder()
                    .appName(sparkConfig.getAppName())
                    .master(sparkConfig.getMaster())
                    .config("spark.driver.memory", sparkConfig.getDriverMemory())
                    .config("spark.executor.memory", sparkConfig.getExecutorMemory())
                    .config("spark.sql.warehouse.dir", sparkConfig.getWarehouseDir())
                    .config("spark.sql.adaptive.enabled", "true")
                    .config("spark.ui.enabled", "true")
                    .config("spark.ui.port", "4040")
                    .getOrCreate();
            
            log.info("Spark Session initialized successfully. Master: {}", sparkConfig.getMaster());
        } catch (Exception e) {
            log.error("Failed to initialize Spark Session", e);
            throw new RuntimeException("Failed to initialize Spark Session", e);
        }
    }

    public SparkSession getSparkSession() {
        if (sparkSession == null || sparkSession.sparkContext().isStopped()) {
            initializeSparkSession();
        }
        return sparkSession;
    }

    public boolean isActive() {
        return sparkSession != null && !sparkSession.sparkContext().isStopped();
    }

    public String getSparkVersion() {
        return sparkSession != null ? sparkSession.version() : "N/A";
    }

    public String getMasterUrl() {
        return sparkSession != null ? sparkSession.sparkContext().master() : "N/A";
    }

    @PreDestroy
    public void shutdown() {
        if (sparkSession != null && !sparkSession.sparkContext().isStopped()) {
            log.info("Shutting down Spark Session...");
            sparkSession.stop();
            log.info("Spark Session stopped successfully");
        }
    }

    public void restartSession() {
        log.info("Restarting Spark Session...");
        shutdown();
        initializeSparkSession();
    }
}
