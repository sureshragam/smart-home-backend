package com.suresh.smarthome.monitoring.collector;

import org.junit.jupiter.api.Test;

class NetworkLatencyCollectorTest {

	@Test
	void shouldCollectNetworkLatency() {

		NetworkLatencyCollector collector = new NetworkLatencyCollector();

		var results = collector.collect();

		results.forEach(result -> {
			System.out.println("Target: " + result.targetName());
			System.out.println("Address: " + result.address());
			System.out.println("Available: " + result.measurementAvailable());
			System.out.println("Average: " + result.averageLatencyMs() + " ms");
			System.out.println("Packet loss: " + result.packetLossPercent() + "%");
		});
	}
}