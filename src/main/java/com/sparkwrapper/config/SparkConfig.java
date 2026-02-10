package com.sparkwrapper.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@Getter
public class SparkConfig {

    @Value("${spark.app.name}")
    private String appName;

    @Value("${spark.master}")
    private String master;

    @Value("${spark.driver.memory}")
    private String driverMemory;

    @Value("${spark.executor.memory}")
    private String executorMemory;

    @Value("${spark.sql.warehouse.dir}")
    private String warehouseDir;

    @Value("${upload.directory}")
    private String uploadDirectory;

    @Value("${temp.directory}")
    private String tempDirectory;

    @Value("${data.preview.max-rows}")
    private int previewMaxRows;

    @Value("${data.page.size}")
    private int pageSize;
}
