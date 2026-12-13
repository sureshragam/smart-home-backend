package com.suresh.smarthome.inventory.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.suresh.smarthome.common.exception.ResourceAlreadyExistsException;
import com.suresh.smarthome.common.exception.ResourceNotFoundException;
import com.suresh.smarthome.inventory.dto.request.AddComponentRequest;
import com.suresh.smarthome.inventory.dto.request.UpdateComponentRequest;
import com.suresh.smarthome.inventory.dto.response.ComponentResponse;
import com.suresh.smarthome.inventory.entity.IotComponent;
import com.suresh.smarthome.inventory.mapper.IotComponentMapper;
import com.suresh.smarthome.inventory.repository.IotComponentRepository;
import com.suresh.smarthome.inventory.repository.IotStockMovementRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class IotComponentService {

    private final IotComponentRepository componentRepository;
    private final IotStockMovementRepository stockMovementRepository;

    @Transactional
    public ComponentResponse addComponent(AddComponentRequest request) {

        String sku = normalizeSku(request.getSku());

        if (sku != null && componentRepository.existsBySku(sku)) {
            throw new ResourceAlreadyExistsException(
                    "Component with SKU '" + sku + "' already exists.");
        }

        IotComponent component = IotComponentMapper.toEntity(request);
        component.setSku(sku);

        IotComponent saved = componentRepository.save(component);
        log.info("Added inventory component {}", saved.getId());

        return toResponseWithStock(saved);
    }

    @Transactional
    public ComponentResponse updateComponent(Long id, UpdateComponentRequest request) {

        IotComponent component = getComponentEntity(id);

        String sku = normalizeSku(request.getSku());

        if (sku != null) {
            componentRepository.findBySku(sku)
                    .filter(existing -> !existing.getId().equals(id))
                    .ifPresent(existing -> {
                        throw new ResourceAlreadyExistsException(
                                "Component with SKU '" + sku + "' already exists.");
                    });
        }

        component.setName(request.getName());
        component.setCategory(request.getCategory());
        component.setSku(sku);
        component.setManufacturer(request.getManufacturer());
        component.setDescription(request.getDescription());
        component.setStockUnit(request.getStockUnit());

        if (request.getMinimumStock() != null) {
            component.setMinimumStock(request.getMinimumStock());
        }

        if (request.getActive() != null) {
            component.setActive(request.getActive());
        }

        IotComponent updated = componentRepository.save(component);
        log.info("Updated inventory component {}", updated.getId());
        return toResponseWithStock(updated);
    }

    public List<ComponentResponse> getAllComponents() {

        return componentRepository.findByActiveTrue()
                .stream()
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .map(this::toResponseWithStock)
                .toList();
    }

    public ComponentResponse getComponent(Long id) {
        return toResponseWithStock(getComponentEntity(id));
    }

    public List<ComponentResponse> getLowStockComponents() {

        return componentRepository.findByActiveTrue()
                .stream()
                .map(this::toResponseWithStock)
                .filter(ComponentResponse::getLowStock)
                .toList();
    }

    private ComponentResponse toResponseWithStock(IotComponent component) {

        BigDecimal currentStock =
                stockMovementRepository.calculateCurrentStock(component.getId());

        boolean lowStock = currentStock.compareTo(component.getMinimumStock()) <= 0;

        ComponentResponse response = IotComponentMapper.toResponse(component);
        response.setCurrentStock(currentStock);
        response.setLowStock(lowStock);

        return response;
    }

    private IotComponent getComponentEntity(Long id) {
        return componentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Component with ID '" + id + "' not found."));
    }

    private String normalizeSku(String sku) {

        if (sku == null || sku.isBlank()) {
            return null;
        }

        return sku.trim();
    }
}
