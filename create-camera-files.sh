
#!/bin/bash
set -e

BASE="src/main/java/com/suresh/smarthome/camera"

mkdir -p "$BASE/controller" "$BASE/dto" "$BASE/service"

# 1. Response DTO
cat > "$BASE/dto/CameraImageResponse.java" <<'EOF'
package com.suresh.smarthome.camera.dto;

import java.time.LocalDateTime;

public record CameraImageResponse(
        Long id,
        String deviceCode,
        LocalDateTime capturedAt,
        LocalDateTime storedAt,
        String filePath,
        Long fileSize,
        String checksum
) {}
EOF

# 2. Upload controller
cat > "$BASE/controller/CameraImageController.java" <<'EOF'
package com.suresh.smarthome.camera.controller;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import com.suresh.smarthome.camera.dto.CameraImageResponse;
import com.suresh.smarthome.camera.entity.CameraImage;
import com.suresh.smarthome.camera.service.CameraImageStorageService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/integration/cameras")
@RequiredArgsConstructor
public class CameraImageController {

    private final CameraImageStorageService storageService;

    @PostMapping(
        value = "/{deviceCode}/images",
        consumes = MediaType.IMAGE_JPEG_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    public CameraImageResponse uploadImage(
            @PathVariable String deviceCode,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime capturedAt,
            @RequestBody byte[] image
    ) throws Exception {

        CameraImage saved = storageService.storeImage(
                deviceCode, image, capturedAt);

        return new CameraImageResponse(
                saved.getId(),
                saved.getDevice().getDeviceCode(),
                saved.getCapturedAt(),
                saved.getStoredAt(),
                saved.getFilePath(),
                saved.getFileSize(),
                saved.getChecksum()
        );
    }
}
EOF

# 3. Safe image storage service
cat > "$BASE/service/CameraImageStorageService.java" <<'EOF'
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

@Service
@RequiredArgsConstructor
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
            return cameraImageRepository.save(cameraImage);

        } catch (Exception exception) {
            try {
                Files.deleteIfExists(temporary);
                Files.deleteIfExists(target);
            } catch (IOException cleanupException) {
                exception.addSuppressed(cleanupException);
            }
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
EOF

echo "Camera image implementation files created successfully."

find "$BASE" -type f | sort

echo "Running Maven tests..."
./mvnw test
