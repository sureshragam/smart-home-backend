package com.suresh.smarthome.inventory.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.suresh.smarthome.common.exception.BadRequestException;
import com.suresh.smarthome.common.exception.ResourceNotFoundException;
import com.suresh.smarthome.inventory.dto.request.RecordStockUsageRequest;
import com.suresh.smarthome.inventory.dto.response.StockMovementResponse;
import com.suresh.smarthome.inventory.entity.IotComponent;
import com.suresh.smarthome.inventory.entity.IotStockMovement;
import com.suresh.smarthome.inventory.enums.StockMovementType;
import com.suresh.smarthome.inventory.repository.IotComponentRepository;
import com.suresh.smarthome.inventory.repository.IotStockMovementRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class IotStockUsageService {

    private final IotComponentRepository componentRepository;
    private final IotStockMovementRepository stockMovementRepository;

    @Transactional
    public StockMovementResponse recordUsage(
            RecordStockUsageRequest request) {

        IotComponent component = componentRepository
                .findByIdForUpdate(request.getComponentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Component with ID '" + request.getComponentId()
                                + "' not found."));

        if (!Boolean.TRUE.equals(component.getActive())) {
            throw new BadRequestException(
                    "Cannot use an inactive component: "
                            + component.getName());
        }

        BigDecimal currentStock = stockMovementRepository
                .calculateCurrentStock(component.getId());

        BigDecimal quantityUsed = request.getQuantity()
                .setScale(3, RoundingMode.UNNECESSARY);

        if (currentStock.compareTo(quantityUsed) < 0) {
            throw new BadRequestException(
                    "Insufficient stock. Available: "
                            + currentStock
                            + ", requested: "
                            + quantityUsed);
        }

        IotStockMovement movement = IotStockMovement.builder()
                .component(component)
                .movementType(StockMovementType.USAGE)
                .quantityChange(quantityUsed.negate())
                .purpose(request.getPurpose().trim())
                .projectName(normalize(request.getProjectName()))
                .notes(normalize(request.getNotes()))
                .movementDate(LocalDateTime.now())
                .build();

        IotStockMovement savedMovement =
                stockMovementRepository.save(movement);

        log.info("Recorded stock usage movement {} for component {}",
                savedMovement.getId(), component.getId());
        return StockMovementResponse.builder()
                .id(savedMovement.getId())
                .componentId(component.getId())
                .componentName(component.getName())
                .purchaseItemId(null)
                .movementType(savedMovement.getMovementType())
                .quantityChange(savedMovement.getQuantityChange())
                .purpose(savedMovement.getPurpose())
                .projectName(savedMovement.getProjectName())
                .notes(savedMovement.getNotes())
                .movementDate(savedMovement.getMovementDate())
                .reversalOfId(null)
                .build();
    }

    public List<StockMovementResponse> getMovementsByComponent(Long componentId) {
        componentRepository.findById(componentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Component with ID '" + componentId + "' not found."));

        return stockMovementRepository
                .findByComponentIdOrderByMovementDateDesc(componentId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<StockMovementResponse> getMovementsByProjectName(String projectName) {
        if (projectName == null || projectName.isBlank()) {
            throw new BadRequestException("Project name is required.");
        }

        return stockMovementRepository
                .findByProjectNameOrderByMovementDateDesc(projectName.trim())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private StockMovementResponse toResponse(IotStockMovement movement) {
        return StockMovementResponse.builder()
                .id(movement.getId())
                .componentId(movement.getComponent().getId())
                .componentName(movement.getComponent().getName())
                .purchaseItemId(movement.getPurchaseItem() != null
                        ? movement.getPurchaseItem().getId() : null)
                .movementType(movement.getMovementType())
                .quantityChange(movement.getQuantityChange())
                .purpose(movement.getPurpose())
                .projectName(movement.getProjectName())
                .notes(movement.getNotes())
                .movementDate(movement.getMovementDate())
                .reversalOfId(movement.getReversalOf() != null
                        ? movement.getReversalOf().getId() : null)
                .build();
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
