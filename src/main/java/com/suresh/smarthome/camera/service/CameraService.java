package com.suresh.smarthome.camera.service;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;

import com.suresh.smarthome.camera.client.TabletCameraClient;
import com.suresh.smarthome.camera.dto.CameraCaptureResponse;
import com.suresh.smarthome.camera.dto.CameraStatusResponse;
import com.suresh.smarthome.common.exception.ResourceNotFoundException;
import com.suresh.smarthome.device.entity.Device;
import com.suresh.smarthome.device.repository.DeviceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CameraService {

    private final DeviceRepository deviceRepository;
    private final TabletCameraClient tabletCameraClient;


    public String switchCamera(String deviceCode) {

        Device device = getDevice(deviceCode);

        String result = tabletCameraClient.switchCamera(device.getIpAddress());
        log.info("Switched camera for device {}", deviceCode);
        return result;
    }

    public CameraCaptureResponse capture(String deviceCode) {

        Device device = getDevice(deviceCode);

        CameraCaptureResponse response =
                tabletCameraClient.capture(device.getIpAddress());
        log.info("Captured image from device {}", deviceCode);
        return response;
    }

    public ByteArrayResource getSnapshot(String deviceCode) {

        Device device = getDevice(deviceCode);

        ByteArrayResource snapshot =
                tabletCameraClient.getSnapshot(device.getIpAddress());
        log.debug("Retrieved camera snapshot for device {}", deviceCode);
        return snapshot;
    }

    private Device getDevice(String deviceCode) {

        return deviceRepository.findByDeviceCode(deviceCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                String.format(
                                        "Device with code '%s' not found.",
                                        deviceCode
                                )));
    }
}