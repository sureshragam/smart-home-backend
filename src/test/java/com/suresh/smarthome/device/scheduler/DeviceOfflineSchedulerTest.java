
package com.suresh.smarthome.device.scheduler;

import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.suresh.smarthome.common.util.DateTimeUtil;
import com.suresh.smarthome.device.entity.Device;
import com.suresh.smarthome.device.enums.DeviceStatus;
import com.suresh.smarthome.device.repository.DeviceRepository;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DeviceOfflineSchedulerTest {

	@Mock
	private DeviceRepository deviceRepository;

	@InjectMocks
	private DeviceOfflineScheduler scheduler;

	@Test
	void shouldMarkStaleOnlineDevicesAsOffline() {

		Device device = new Device();
		device.setDeviceCode("ESP32-TEST-001");
		device.setStatus(DeviceStatus.ONLINE);
		device.setLastSeen(DateTimeUtil.now().minusMinutes(5));

		when(deviceRepository.findByLastSeenBeforeAndStatus(any(LocalDateTime.class), eq(DeviceStatus.ONLINE)))
				.thenReturn(List.of(device));

		scheduler.markOfflineDevices();

		assertEquals(DeviceStatus.OFFLINE, device.getStatus());

		ArgumentCaptor<LocalDateTime> thresholdCaptor = ArgumentCaptor.forClass(LocalDateTime.class);

		verify(deviceRepository).findByLastSeenBeforeAndStatus(thresholdCaptor.capture(), eq(DeviceStatus.ONLINE));

		assertTrue(thresholdCaptor.getValue().isAfter(DateTimeUtil.now().minusSeconds(95)));

		verify(deviceRepository).saveAll(List.of(device));
	}

	@Test
	void shouldNotSaveAnythingWhenNoStaleDevicesExist() {

		when(deviceRepository.findByLastSeenBeforeAndStatus(any(LocalDateTime.class), eq(DeviceStatus.ONLINE)))
				.thenReturn(List.of());

		scheduler.markOfflineDevices();

		verify(deviceRepository, never()).saveAll(anyList());
	}
}
