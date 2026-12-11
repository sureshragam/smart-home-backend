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
