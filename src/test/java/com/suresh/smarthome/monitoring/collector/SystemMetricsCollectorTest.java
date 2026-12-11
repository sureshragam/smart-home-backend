package com.suresh.smarthome.monitoring.collector;

import org.junit.jupiter.api.Test;

class SystemMetricsCollectorTest {

	@Test
	void shouldCollectSystemMetrics() throws InterruptedException {
		SystemMetricsCollector collector = new SystemMetricsCollector();

		// First sample initializes CPU tick comparison
		collector.collect();

		Thread.sleep(1000);

		var metrics = collector.collect();

		System.out.println("CPU Usage: " + metrics.cpuUsagePercent() + "%");
		System.out.println("RAM Used: " + metrics.usedMemoryBytes() / (1024 * 1024) + " MB");
		System.out.println("RAM Total: " + metrics.totalMemoryBytes() / (1024 * 1024) + " MB");
		System.out.println("Disk Used: " + metrics.usedDiskBytes() / (1024 * 1024 * 1024) + " GB");
		System.out.println("Disk Total: " + metrics.totalDiskBytes() / (1024 * 1024 * 1024) + " GB");
		System.out.println("CPU Temperature: " + metrics.cpuTemperatureCelsius() + " °C");
	}
}