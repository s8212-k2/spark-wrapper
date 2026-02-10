package com.sparkwrapper.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QueryHistory {
    private String query;
    private LocalDateTime executedAt;
    private long executionTime;
    private boolean success;
    private String errorMessage;
    private long resultCount;
}
