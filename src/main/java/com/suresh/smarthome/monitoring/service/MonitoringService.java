package com.suresh.smarthome.monitoring.service;

import com.suresh.smarthome.monitoring.collector.NetworkLatencyCollector;
import com.suresh.smarthome.monitoring.collector.NetworkMetricsCollector;
import com.suresh.smarthome.monitoring.collector.SystemMetricsCollector;
import com.suresh.smarthome.monitoring.dto.*;
import com.suresh.smarthome.monitoring.entity.NetworkLatencyMetric;
import com.suresh.smarthome.monitoring.entity.NetworkMetric;
import com.suresh.smarthome.monitoring.entity.ServerMetric;
import com.suresh.smarthome.monitoring.repository.NetworkLatencyMetricRepository;
import com.suresh.smarthome.monitoring.repository.NetworkMetricRepository;
import com.suresh.smarthome.monitoring.repository.ServerMetricRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class MonitoringService {

    private final SystemMetricsCollector systemMetricsCollector;
    private final NetworkMetricsCollector networkMetricsCollector;
    private final NetworkLatencyCollector networkLatencyCollector;

    private final ServerMetricRepository serverMetricRepository;
    private final NetworkMetricRepository networkMetricRepository;
    private final NetworkLatencyMetricRepository networkLatencyMetricRepository;

    @Transactional
    public void collectAndStore() {
        collectServerMetrics();
        collectNetworkMetrics();
        collectLatencyMetrics();
    }

    private void collectServerMetrics() {
        try {
            SystemMetricsCollector.SystemMetrics metrics =
                    systemMetricsCollector.collect();

            ServerMetric entity = ServerMetric.builder()
                    .cpuUsagePercent(metrics.cpuUsagePercent())
                    .usedMemoryBytes(metrics.usedMemoryBytes())
                    .totalMemoryBytes(metrics.totalMemoryBytes())
                    .usedDiskBytes(metrics.usedDiskBytes())
                    .totalDiskBytes(metrics.totalDiskBytes())
                    .cpuTemperatureCelsius(metrics.cpuTemperatureCelsius())
                    .build();

            serverMetricRepository.save(entity);
        } catch (Exception exception) {
            log.error("Failed to collect server metrics", exception);
        }
    }

    private void collectNetworkMetrics() {
        try {
            for (NetworkMetricsCollector.NetworkMetrics metrics :
                    networkMetricsCollector.collect()) {

                String ipv4Addresses = metrics.ipv4Addresses() == null
                        ? null
                        : String.join(",", metrics.ipv4Addresses());

                NetworkMetric entity = NetworkMetric.builder()
                        .interfaceName(metrics.interfaceName())
                        .displayName(metrics.displayName())
                        .ipv4Addresses(ipv4Addresses)
                        .bytesReceived(metrics.bytesReceived())
                        .bytesSent(metrics.bytesSent())
                        .packetsReceived(metrics.packetsReceived())
                        .packetsSent(metrics.packetsSent())
                        .speedBitsPerSecond(metrics.speedBitsPerSecond() == 0
                                ? null : metrics.speedBitsPerSecond())
                        .downloadBytesPerSecond(metrics.downloadBytesPerSecond())
                        .uploadBytesPerSecond(metrics.uploadBytesPerSecond())
                        .build();

                networkMetricRepository.save(entity);
            }
        } catch (Exception exception) {
            log.error("Failed to collect network metrics", exception);
        }
    }

    private void collectLatencyMetrics() {
        try {
            for (NetworkLatencyCollector.LatencyMetrics metrics :
                    networkLatencyCollector.collect()) {

                NetworkLatencyMetric entity = NetworkLatencyMetric.builder()
                        .targetName(metrics.targetName())
                        .address(metrics.address())
                        .averageLatencyMs(metrics.averageLatencyMs())
                        .minimumLatencyMs(metrics.minimumLatencyMs())
                        .maximumLatencyMs(metrics.maximumLatencyMs())
                        .packetLossPercent(metrics.packetLossPercent())
                        .measurementAvailable(metrics.measurementAvailable())
                        .build();

                networkLatencyMetricRepository.save(entity);
            }
        } catch (Exception exception) {
            log.error("Failed to collect network latency metrics", exception);
        }
    }

    @Transactional(readOnly = true)
    public MonitoringDashboardResponse getLatestMetrics() {

        List<ServerMetric> serverMetrics =
                serverMetricRepository.findTop60ByOrderByCreatedAtDesc();

        ServerMetricResponse server = serverMetrics.isEmpty()
                ? null
                : toServerResponse(serverMetrics.get(0));

        Map<String, NetworkMetric> latestNetworks = new LinkedHashMap<>();

        for (NetworkMetric metric :
                networkMetricRepository.findTop100ByOrderByCreatedAtDesc()) {
            latestNetworks.putIfAbsent(metric.getInterfaceName(), metric);
        }

        Map<String, NetworkLatencyMetric> latestLatencies =
                new LinkedHashMap<>();

        for (NetworkLatencyMetric metric :
                networkLatencyMetricRepository.findTop100ByOrderByCreatedAtDesc()) {
            latestLatencies.putIfAbsent(metric.getTargetName(), metric);
        }

        return new MonitoringDashboardResponse(
                server,
                latestNetworks.values().stream()
                        .map(this::toNetworkResponse)
                        .toList(),
                latestLatencies.values().stream()
                        .map(this::toLatencyResponse)
                        .toList()
        );
    }

    @Transactional(readOnly = true)
    public List<ServerMetricResponse> getServerHistory() {
        return serverMetricRepository.findTop60ByOrderByCreatedAtDesc()
                .stream()
                .map(this::toServerResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NetworkMetricResponse> getNetworkHistory(String interfaceName) {

        List<NetworkMetric> metrics =
                interfaceName == null || interfaceName.isBlank()
                        ? networkMetricRepository.findTop100ByOrderByCreatedAtDesc()
                        : networkMetricRepository
                                .findTop60ByInterfaceNameOrderByCreatedAtDesc(interfaceName);

        return metrics.stream()
                .map(this::toNetworkResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<NetworkLatencyMetricResponse> getLatencyHistory(String targetName) {

        List<NetworkLatencyMetric> metrics =
                targetName == null || targetName.isBlank()
                        ? networkLatencyMetricRepository.findTop100ByOrderByCreatedAtDesc()
                        : networkLatencyMetricRepository
                                .findTop60ByTargetNameOrderByCreatedAtDesc(targetName);

        return metrics.stream()
                .map(this::toLatencyResponse)
                .toList();
    }

    private ServerMetricResponse toServerResponse(ServerMetric metric) {
        return new ServerMetricResponse(
                metric.getCpuUsagePercent(),
                metric.getUsedMemoryBytes(),
                metric.getTotalMemoryBytes(),
                metric.getUsedDiskBytes(),
                metric.getTotalDiskBytes(),
                metric.getCpuTemperatureCelsius(),
                metric.getCreatedAt()
        );
    }

    private NetworkMetricResponse toNetworkResponse(NetworkMetric metric) {
        return new NetworkMetricResponse(
                metric.getInterfaceName(),
                metric.getDisplayName(),
                metric.getIpv4Addresses(),
                metric.getBytesReceived(),
                metric.getBytesSent(),
                metric.getPacketsReceived(),
                metric.getPacketsSent(),
                metric.getSpeedBitsPerSecond(),
                metric.getDownloadBytesPerSecond(),
                metric.getUploadBytesPerSecond(),
                metric.getCreatedAt()
        );
    }

    private NetworkLatencyMetricResponse toLatencyResponse(
            NetworkLatencyMetric metric) {
        return new NetworkLatencyMetricResponse(
                metric.getTargetName(),
                metric.getAddress(),
                metric.getAverageLatencyMs(),
                metric.getMinimumLatencyMs(),
                metric.getMaximumLatencyMs(),
                metric.getPacketLossPercent(),
                metric.getMeasurementAvailable(),
                metric.getCreatedAt()
        );
    }
}
