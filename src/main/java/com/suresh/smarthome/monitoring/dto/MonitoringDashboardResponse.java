package com.suresh.smarthome.monitoring.dto;

import java.util.List;

public record MonitoringDashboardResponse(
        ServerMetricResponse server,
        List<NetworkMetricResponse> networks,
        List<NetworkLatencyMetricResponse> latencies
) {}
