
package com.suresh.smarthome.monitoring.collector;

import java.io.IOException;
import java.net.Inet4Address;
import java.net.NetworkInterface;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;


import oshi.SystemInfo;
import oshi.hardware.NetworkIF;

@Component
public class NetworkMetricsCollector {

	private final SystemInfo systemInfo = new SystemInfo();

	private final Map<String, PreviousNetworkStats> previousStats = new HashMap<>();

	public List<NetworkMetrics> collect() {

		if (System.getProperty("os.name").toLowerCase().contains("linux")) {
			return collectLinux();
		}

		return collectUsingOshi();
	}

	private List<NetworkMetrics> collectLinux() {

		List<NetworkMetrics> metrics = new ArrayList<>();

		long currentTime = System.nanoTime();

		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();

			while (interfaces.hasMoreElements()) {

				NetworkInterface networkInterface = interfaces.nextElement();

				String name = networkInterface.getName();

				try {
					Path statsPath = Path.of("/sys/class/net", name, "statistics");

					long bytesReceived = readCounter(statsPath, "rx_bytes");

					long bytesSent = readCounter(statsPath, "tx_bytes");

					long packetsReceived = readCounter(statsPath, "rx_packets");

					long packetsSent = readCounter(statsPath, "tx_packets");

					double downloadSpeed = 0;
					double uploadSpeed = 0;

					PreviousNetworkStats previous = previousStats.get(name);

					if (previous != null) {

						double elapsedSeconds = (currentTime - previous.timestampNanos()) / 1_000_000_000.0;

						if (elapsedSeconds > 0 && bytesReceived >= previous.bytesReceived()
								&& bytesSent >= previous.bytesSent()) {

							downloadSpeed = (bytesReceived - previous.bytesReceived()) / elapsedSeconds;

							uploadSpeed = (bytesSent - previous.bytesSent()) / elapsedSeconds;
						}
					}

					previousStats.put(name, new PreviousNetworkStats(bytesReceived, bytesSent, currentTime));

					List<String> ipv4Addresses = new ArrayList<>();

					Enumeration<java.net.InetAddress> addresses = networkInterface.getInetAddresses();

					while (addresses.hasMoreElements()) {

						var address = addresses.nextElement();

						if (address instanceof Inet4Address) {
							ipv4Addresses.add(address.getHostAddress());
						}
					}

					metrics.add(new NetworkMetrics(name, networkInterface.getDisplayName(),
							ipv4Addresses.toArray(new String[0]), bytesReceived, bytesSent, packetsReceived,
							packetsSent, 0, // Link speed unavailable through this driver
							downloadSpeed, uploadSpeed));

				} catch (IOException | NumberFormatException exception) {

					System.err.println("Unable to collect network metrics for " + name + ": " + exception.getMessage());
				}
			}

		} catch (Exception exception) {

			System.err.println("Unable to enumerate network interfaces: " + exception.getMessage());
		}

		return metrics;
	}

	private long readCounter(Path statsPath, String counter) throws IOException {

		String value = Files.readString(statsPath.resolve(counter)).trim();

		return Long.parseUnsignedLong(value);
	}

	private List<NetworkMetrics> collectUsingOshi() {

		List<NetworkMetrics> metrics = new ArrayList<>();

		long currentTime = System.nanoTime();

		for (NetworkIF networkIF : systemInfo.getHardware().getNetworkIFs()) {

			try {
				networkIF.updateAttributes();

				String name = networkIF.getName();

				long bytesReceived = networkIF.getBytesRecv();
				long bytesSent = networkIF.getBytesSent();

				double downloadSpeed = 0;
				double uploadSpeed = 0;

				PreviousNetworkStats previous = previousStats.get(name);

				if (previous != null) {

					double elapsedSeconds = (currentTime - previous.timestampNanos()) / 1_000_000_000.0;

					if (elapsedSeconds > 0 && bytesReceived >= previous.bytesReceived()
							&& bytesSent >= previous.bytesSent()) {

						downloadSpeed = (bytesReceived - previous.bytesReceived()) / elapsedSeconds;

						uploadSpeed = (bytesSent - previous.bytesSent()) / elapsedSeconds;
					}
				}

				previousStats.put(name, new PreviousNetworkStats(bytesReceived, bytesSent, currentTime));

				metrics.add(new NetworkMetrics(name, networkIF.getDisplayName(), networkIF.getIPv4addr(), bytesReceived,
						bytesSent, networkIF.getPacketsRecv(), networkIF.getPacketsSent(), networkIF.getSpeed(),
						downloadSpeed, uploadSpeed));

			} catch (Exception exception) {

				System.err
						.println("Unable to collect interface " + networkIF.getName() + ": " + exception.getMessage());
			}
		}

		return metrics;
	}

	private record PreviousNetworkStats(long bytesReceived, long bytesSent, long timestampNanos) {
	}

	public record NetworkMetrics(String interfaceName, String displayName, String[] ipv4Addresses, long bytesReceived,
			long bytesSent, long packetsReceived, long packetsSent, long speedBitsPerSecond,
			double downloadBytesPerSecond, double uploadBytesPerSecond) {

		@Override
		public String toString() {
			return "NetworkMetrics[" + "interfaceName=" + interfaceName + ", displayName=" + displayName
					+ ", ipv4Addresses=" + Arrays.toString(ipv4Addresses) + ", bytesReceived=" + bytesReceived
					+ ", bytesSent=" + bytesSent + ", packetsReceived=" + packetsReceived + ", packetsSent="
					+ packetsSent + ", speedBitsPerSecond=" + speedBitsPerSecond + ", downloadBytesPerSecond="
					+ downloadBytesPerSecond + ", uploadBytesPerSecond=" + uploadBytesPerSecond + ']';
		}
	}
}
