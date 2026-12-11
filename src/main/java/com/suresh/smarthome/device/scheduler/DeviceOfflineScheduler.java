
package com.suresh.smarthome.device.scheduler;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.suresh.smarthome.common.util.DateTimeUtil;
import com.suresh.smarthome.device.entity.Device;
import com.suresh.smarthome.device.enums.DeviceStatus;
import com.suresh.smarthome.device.repository.DeviceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeviceOfflineScheduler {

	private final DeviceRepository deviceRepository;

	@Transactional
	@Scheduled(fixedRate = 30000)
	public void markOfflineDevices() {

		LocalDateTime threshold = DateTimeUtil.now().minusSeconds(90);

		List<Device> staleDevices = deviceRepository.findByLastSeenBeforeAndStatus(threshold, DeviceStatus.ONLINE);

		if (staleDevices.isEmpty()) {
			return;
		}

		staleDevices.forEach(device -> {
			device.setStatus(DeviceStatus.OFFLINE);
			log.info("Device marked OFFLINE: {}", device.getDeviceCode());
		});

		deviceRepository.saveAll(staleDevices);
	}
}
