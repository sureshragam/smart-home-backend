package com.suresh.smarthome.inventory.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.suresh.smarthome.inventory.dto.request.AddComponentRequest;
import com.suresh.smarthome.inventory.dto.request.UpdateComponentRequest;
import com.suresh.smarthome.inventory.dto.response.ComponentResponse;
import com.suresh.smarthome.inventory.service.IotComponentService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory/components")
@RequiredArgsConstructor
@Tag(
        name = "IoT Components",
        description = "APIs for managing the IoT component catalogue and stock levels."
)
public class IotComponentController {

    private final IotComponentService componentService;

    @Operation(summary = "Add a new component")
    @PostMapping
    public ResponseEntity<ComponentResponse> addComponent(
            @Valid @RequestBody AddComponentRequest request) {

        ComponentResponse response = componentService.addComponent(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Get all components")
    @GetMapping
    public List<ComponentResponse> getAllComponents() {
        return componentService.getAllComponents();
    }

    @Operation(summary = "Get component by ID")
    @GetMapping("/{id}")
    public ComponentResponse getComponent(@PathVariable Long id) {
        return componentService.getComponent(id);
    }

    @Operation(summary = "Update a component")
    @PutMapping("/{id}")
    public ComponentResponse updateComponent(
            @PathVariable Long id,
            @Valid @RequestBody UpdateComponentRequest request) {

        return componentService.updateComponent(id, request);
    }

    @Operation(summary = "Get components with low stock")
    @GetMapping("/low-stock")
    public List<ComponentResponse> getLowStockComponents() {
        return componentService.getLowStockComponents();
    }
}
