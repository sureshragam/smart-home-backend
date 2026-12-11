package com.suresh.smarthome.monitoring.dto;

import java.time.LocalDateTime;

public record NetworkMetricResponse(
        String interfaceName,
        String displayName,
        String ipv4Addresses,
        Long bytesReceived,
        Long bytesSent,
        Long packetsReceived,
        Long packetsSent,
        Long speedBitsPerSecond,
        Double downloadBytesPerSecond,
        Double uploadBytesPerSecond,
        LocalDateTime createdAt
) {}
