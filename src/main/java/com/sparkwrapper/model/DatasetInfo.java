package com.sparkwrapper.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DatasetInfo {
    private String name;
    private String path;
    private String format;
    private long rowCount;
    private int columnCount;
    private List<ColumnInfo> schema;
    private LocalDateTime loadedAt;
    private long sizeInBytes;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ColumnInfo {
        private String name;
        private String dataType;
        private boolean nullable;
    }
}
