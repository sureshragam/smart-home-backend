package com.suresh.smarthome.monitoring.collector;

import org.junit.jupiter.api.Test;

class NetworkMetricsCollectorTest {

	@Test
	void shouldCollectNetworkTrafficRates() throws InterruptedException {

		NetworkMetricsCollector collector = new NetworkMetricsCollector();

		// Establish baseline
		collector.collect();

		// Allow time for network traffic
		Thread.sleep(2000);

		// Download a small test file to generate traffic
		var interfaces = collector.collect();

		interfaces.forEach(network -> {
			System.out.println("Interface: " + network.interfaceName());
			System.out.println("IPv4: " + String.join(", ", network.ipv4Addresses()));

			System.out.println("Download: " + network.downloadBytesPerSecond() / 1024 + " KB/s");

			System.out.println("Upload: " + network.uploadBytesPerSecond() / 1024 + " KB/s");

			System.out.println("--------------------------------");
		});
	}
}