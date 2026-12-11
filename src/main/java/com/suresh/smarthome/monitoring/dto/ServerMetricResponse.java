package com.suresh.smarthome.monitoring.dto;

import java.time.LocalDateTime;

public record ServerMetricResponse(
        Double cpuUsagePercent,
        Long usedMemoryBytes,
        Long totalMemoryBytes,
        Long usedDiskBytes,
        Long totalDiskBytes,
        Double cpuTemperatureCelsius,
        LocalDateTime createdAt
) {}
