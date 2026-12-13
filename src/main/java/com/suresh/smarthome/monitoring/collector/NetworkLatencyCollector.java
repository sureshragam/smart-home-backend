
package com.suresh.smarthome.monitoring.collector;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Component;

@Component
@Slf4j
public class NetworkLatencyCollector {

	private static final int PING_COUNT = 3;
	private static final int PING_TIMEOUT_SECONDS = 2;
	private static final int PROCESS_TIMEOUT_SECONDS = 12;

	private static final Pattern PACKET_LOSS = Pattern.compile("(\\d+(?:\\.\\d+)?)% packet loss");

	private static final Pattern RTT = Pattern.compile("(?:rtt|round-trip) min/avg/max/(?:mdev|stddev) = "
			+ "(\\d+(?:\\.\\d+)?)/" + "(\\d+(?:\\.\\d+)?)/" + "(\\d+(?:\\.\\d+)?)/" + "(\\d+(?:\\.\\d+)?)");

	public List<LatencyMetrics> collect() {

		List<LatencyMetrics> results = new ArrayList<>();

		results.add(measure("Router", "192.168.1.1"));
		results.add(measure("Internet", "1.1.1.1"));

		return results;
	}

	private LatencyMetrics measure(String targetName, String address) {

		Process process = null;

		try {
			ProcessBuilder builder = new ProcessBuilder("ping", "-n", "-c", String.valueOf(PING_COUNT), "-W",
					String.valueOf(PING_TIMEOUT_SECONDS), address);

			builder.redirectErrorStream(true);

			process = builder.start();

			Process pingProcess = process;

			// Read output concurrently to avoid process output-buffer deadlock.
			var outputFuture = java.util.concurrent.CompletableFuture.supplyAsync(() -> {
				try (BufferedReader reader = new BufferedReader(new InputStreamReader(pingProcess.getInputStream()))) {

					return reader.lines().collect(Collectors.joining("\n"));

				} catch (Exception exception) {
					throw new java.util.concurrent.CompletionException(exception);
				}
			});

			boolean completed = process.waitFor(PROCESS_TIMEOUT_SECONDS, TimeUnit.SECONDS);

			if (!completed) {
				process.destroyForcibly();
				outputFuture.cancel(true);
				log.warn("Latency measurement timed out for target {}",
						targetName);
				return unavailable(targetName, address);
			}

			String response = outputFuture.get(2, TimeUnit.SECONDS);

			double packetLoss = 100;

			Double min = null;
			Double average = null;
			Double max = null;

			Matcher lossMatcher = PACKET_LOSS.matcher(response);

			if (lossMatcher.find()) {
				packetLoss = Double.parseDouble(lossMatcher.group(1));
			}

			Matcher rttMatcher = RTT.matcher(response);

			if (rttMatcher.find()) {
				min = Double.parseDouble(rttMatcher.group(1));
				average = Double.parseDouble(rttMatcher.group(2));
				max = Double.parseDouble(rttMatcher.group(3));
			}

			return new LatencyMetrics(targetName, address, average, min, max, packetLoss, average != null);

		} catch (Exception exception) {

			log.warn("Unable to measure latency for target {}",
					targetName, exception);
			return unavailable(targetName, address);

		} finally {

			if (process != null && process.isAlive()) {
				process.destroyForcibly();
			}
		}
	}

	private LatencyMetrics unavailable(String targetName, String address) {

		return new LatencyMetrics(targetName, address, null, null, null, 100, false);
	}

	public record LatencyMetrics(String targetName, String address, Double averageLatencyMs, Double minimumLatencyMs,
			Double maximumLatencyMs, double packetLossPercent, boolean measurementAvailable) {
	}
}
