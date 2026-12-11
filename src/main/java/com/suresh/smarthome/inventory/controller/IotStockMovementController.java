package com.suresh.smarthome.inventory.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.suresh.smarthome.inventory.dto.request.RecordStockUsageRequest;
import com.suresh.smarthome.inventory.dto.response.StockMovementResponse;
import com.suresh.smarthome.inventory.service.IotStockUsageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@Tag(
        name = "IoT Inventory Movements",
        description = "APIs for recording component usage and viewing stock movement history."
)
public class IotStockMovementController {

    private final IotStockUsageService stockUsageService;

    @Operation(summary = "Record component usage")
    @PostMapping("/usage")
    public ResponseEntity<StockMovementResponse> recordUsage(
            @Valid @RequestBody RecordStockUsageRequest request) {

        StockMovementResponse response =
                stockUsageService.recordUsage(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get stock movement history for a component")
    @GetMapping("/movements/{componentId}")
    public List<StockMovementResponse> getMovementsByComponent(
            @PathVariable Long componentId) {

        return stockUsageService.getMovementsByComponent(componentId);
    }

    @Operation(summary = "Get stock movement history for a project")
    @GetMapping("/movements/project/{projectName}")
    public List<StockMovementResponse> getMovementsByProject(
            @PathVariable String projectName) {

        return stockUsageService.getMovementsByProjectName(projectName);
    }
}
