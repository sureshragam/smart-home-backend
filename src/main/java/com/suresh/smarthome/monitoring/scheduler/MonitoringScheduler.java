package com.suresh.smarthome.monitoring.scheduler;

import com.suresh.smarthome.monitoring.service.MonitoringService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class MonitoringScheduler {

    private final MonitoringService monitoringService;

    @Scheduled(
            fixedDelayString = "${monitoring.collection-interval-ms:60000}",
            initialDelayString = "${monitoring.initial-delay-ms:10000}"
    )
    public void collectMetrics() {
        log.info("Starting infrastructure metrics collection");

        try {
            monitoringService.collectAndStore();
            log.info("Infrastructure metrics collection completed");
        } catch (Exception exception) {
            log.error("Infrastructure metrics collection failed", exception);
        }
    }
}
