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
