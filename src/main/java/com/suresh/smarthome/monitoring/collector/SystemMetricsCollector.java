
package com.suresh.smarthome.monitoring.collector;

import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.Sensors;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;
import org.springframework.stereotype.Component;


@Component
public class SystemMetricsCollector {

	private final SystemInfo systemInfo = new SystemInfo();
	private final CentralProcessor processor = systemInfo.getHardware().getProcessor();
	private final GlobalMemory memory = systemInfo.getHardware().getMemory();
	private final Sensors sensors = systemInfo.getHardware().getSensors();
	private final OperatingSystem operatingSystem = systemInfo.getOperatingSystem();

	private long[] previousCpuTicks = processor.getSystemCpuLoadTicks();

	public SystemMetrics collect() {

		double cpuUsage = processor.getSystemCpuLoadBetweenTicks(previousCpuTicks) * 100;

		previousCpuTicks = processor.getSystemCpuLoadTicks();

		long totalMemory = memory.getTotal();
		long availableMemory = memory.getAvailable();
		long usedMemory = totalMemory - availableMemory;

		FileSystem fileSystem = operatingSystem.getFileSystem();

		long totalDisk = 0;
		long usableDisk = 0;

		for (OSFileStore store : fileSystem.getFileStores()) {
			if ("/".equals(store.getMount())) {
				totalDisk = store.getTotalSpace();
				usableDisk = store.getUsableSpace();
				break;
			}
		}

		long usedDisk = totalDisk - usableDisk;

		double cpuTemperature = sensors.getCpuTemperature();

		Double temperature = cpuTemperature > 0 ? cpuTemperature : null;

		return new SystemMetrics(cpuUsage, usedMemory, totalMemory, usedDisk, totalDisk, temperature);
	}

	public record SystemMetrics(double cpuUsagePercent, long usedMemoryBytes, long totalMemoryBytes, long usedDiskBytes,
			long totalDiskBytes, Double cpuTemperatureCelsius) {
	}
}
