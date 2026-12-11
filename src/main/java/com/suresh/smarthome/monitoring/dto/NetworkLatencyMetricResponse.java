package com.suresh.smarthome.monitoring.dto;

import java.time.LocalDateTime;

public record NetworkLatencyMetricResponse(
        String targetName,
        String address,
        Double averageLatencyMs,
        Double minimumLatencyMs,
        Double maximumLatencyMs,
        Double packetLossPercent,
        Boolean measurementAvailable,
        LocalDateTime createdAt
) {}
