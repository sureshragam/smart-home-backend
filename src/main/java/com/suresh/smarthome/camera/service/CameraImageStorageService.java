package com.suresh.smarthome.camera.service;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.suresh.smarthome.camera.entity.CameraImage;
import com.suresh.smarthome.camera.repository.CameraImageRepository;
import com.suresh.smarthome.device.entity.Device;
import com.suresh.smarthome.device.enums.DeviceType;
import com.suresh.smarthome.device.repository.DeviceRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CameraImageStorageService {

    private static final int MAX_IMAGE_SIZE = 2 * 1024 * 1024;
    private static final String CONTENT_TYPE = "image/jpeg";

    private final CameraImageRepository cameraImageRepository;
    private final DeviceRepository deviceRepository;

    @Value("${camera.storage.location}")
    private String storageLocation;

    public CameraImage storeImage(
            String deviceCode,
            byte[] image,
            LocalDateTime capturedAt
    ) throws Exception {

        if (image == null || image.length == 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Image is empty");
        }

        if (image.length > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(
                    HttpStatus.PAYLOAD_TOO_LARGE,
                    "Image exceeds 2 MB limit");
        }

        validateJpeg(image);

        Device device = deviceRepository.findByDeviceCode(deviceCode)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Camera device not found"));

        if (device.getType() != DeviceType.ESP32_CAM) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Device is not an ESP32 camera");
        }

        LocalDateTime now = LocalDateTime.now();

        if (capturedAt == null) {
            capturedAt = now;
        }

        Path root = Path.of(storageLocation)
                .toAbsolutePath()
                .normalize();

        String datePath = now.format(
                DateTimeFormatter.ofPattern("yyyy/MM/dd"));

        String filename = UUID.randomUUID() + ".jpg";

        Path directory = root
                .resolve(device.getLocation().name().toLowerCase())
                .resolve(datePath)
                .normalize();

        if (!directory.startsWith(root)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid storage path");
        }

        Files.createDirectories(directory);

        Path target = directory.resolve(filename);
        Path temporary = directory.resolve(filename + ".tmp");

        try {
            Files.write(temporary, image);

            try {
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, target);
            }

            CameraImage cameraImage = CameraImage.builder()
                    .device(device)
                    .capturedAt(capturedAt)
                    .storedAt(now)
                    .filePath(root.relativize(target).toString())
                    .fileSize((long) image.length)
                    .contentType(CONTENT_TYPE)
                    .checksum(calculateSha256(image))
                    .build();

            // Repository save commits its own transaction.
            // A failed save is caught below and the file is removed.
            CameraImage savedImage = cameraImageRepository.save(cameraImage);
            log.info("Stored camera image {} for device {} ({} bytes)",
                    savedImage.getId(), deviceCode, image.length);
            return savedImage;

        } catch (Exception exception) {
            try {
                Files.deleteIfExists(temporary);
                Files.deleteIfExists(target);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
            log.warn("Failed to store camera image for device {}", deviceCode);
            throw exception;
        }
    }

    private void validateJpeg(byte[] image) {
        if (image.length < 4
                || (image[0] & 0xFF) != 0xFF
                || (image[1] & 0xFF) != 0xD8
                || (image[image.length - 2] & 0xFF) != 0xFF
                || (image[image.length - 1] & 0xFF) != 0xD9) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid JPEG image");
        }
    }

    private String calculateSha256(byte[] image) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return HexFormat.of().formatHex(digest.digest(image));
    }
}
