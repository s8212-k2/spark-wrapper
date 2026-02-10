package com.sparkwrapper.service;

import com.sparkwrapper.config.SparkConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SparkSessionManagerTest {

    @Mock
    private SparkConfig sparkConfig;

    private SparkSessionManager sparkSessionManager;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(sparkConfig.getAppName()).thenReturn("Test Spark App");
        when(sparkConfig.getMaster()).thenReturn("local[*]");
        when(sparkConfig.getDriverMemory()).thenReturn("1g");
        when(sparkConfig.getExecutorMemory()).thenReturn("1g");
        when(sparkConfig.getWarehouseDir()).thenReturn("./test-warehouse");
        
        sparkSessionManager = new SparkSessionManager(sparkConfig);
    }

    @Test
    void testInitializeSparkSession() {
        sparkSessionManager.initializeSparkSession();
        assertTrue(sparkSessionManager.isActive());
        assertNotNull(sparkSessionManager.getSparkSession());
    }

    @Test
    void testGetSparkVersion() {
        sparkSessionManager.initializeSparkSession();
        String version = sparkSessionManager.getSparkVersion();
        assertNotNull(version);
        assertNotEquals("N/A", version);
    }

    @Test
    void testShutdown() {
        sparkSessionManager.initializeSparkSession();
        sparkSessionManager.shutdown();
        assertFalse(sparkSessionManager.isActive());
    }
}
