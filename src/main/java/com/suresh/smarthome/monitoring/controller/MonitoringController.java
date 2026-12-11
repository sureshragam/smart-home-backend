package com.suresh.smarthome.monitoring.controller;

import com.suresh.smarthome.monitoring.dto.*;
import com.suresh.smarthome.monitoring.service.MonitoringService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
@RequiredArgsConstructor
@Tag(
        name = "Infrastructure Monitoring",
        description = "APIs for server, network and latency monitoring."
)
public class MonitoringController {

    private final MonitoringService monitoringService;

    @GetMapping("/latest")
    @Operation(summary = "Get latest infrastructure metrics")
    public MonitoringDashboardResponse getLatestMetrics() {
        return monitoringService.getLatestMetrics();
    }

    @GetMapping("/server/history")
    @Operation(summary = "Get server metrics history")
    public List<ServerMetricResponse> getServerHistory() {
        return monitoringService.getServerHistory();
    }

    @GetMapping("/network/history")
    @Operation(summary = "Get network metrics history")
    public List<NetworkMetricResponse> getNetworkHistory(
            @RequestParam(required = false) String interfaceName) {
        return monitoringService.getNetworkHistory(interfaceName);
    }

    @GetMapping("/latency/history")
    @Operation(summary = "Get network latency history")
    public List<NetworkLatencyMetricResponse> getLatencyHistory(
            @RequestParam(required = false) String targetName) {
        return monitoringService.getLatencyHistory(targetName);
    }
}
