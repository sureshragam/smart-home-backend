package com.suresh.smarthome.inventory.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.suresh.smarthome.common.exception.BadRequestException;
import com.suresh.smarthome.common.exception.ResourceNotFoundException;
import com.suresh.smarthome.inventory.dto.request.CreatePurchaseRequest;
import com.suresh.smarthome.inventory.dto.request.PurchaseItemRequest;
import com.suresh.smarthome.inventory.dto.response.PurchaseResponse;
import com.suresh.smarthome.inventory.entity.IotComponent;
import com.suresh.smarthome.inventory.entity.IotPurchase;
import com.suresh.smarthome.inventory.entity.IotPurchaseItem;
import com.suresh.smarthome.inventory.entity.IotStockMovement;
import com.suresh.smarthome.inventory.enums.PurchaseStatus;
import com.suresh.smarthome.inventory.enums.StockMovementType;
import com.suresh.smarthome.inventory.mapper.IotPurchaseMapper;
import com.suresh.smarthome.inventory.repository.IotComponentRepository;
import com.suresh.smarthome.inventory.repository.IotPurchaseItemRepository;
import com.suresh.smarthome.inventory.repository.IotPurchaseRepository;
import com.suresh.smarthome.inventory.repository.IotStockMovementRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class IotPurchaseService {

    private static final int STOCK_SCALE = 3;
    private static final int MONEY_SCALE = 2;
    private static final BigDecimal MAX_STOCK_QUANTITY =
            new BigDecimal("99999999999.999");

    private static final BigDecimal MAX_LINE_TOTAL =
            new BigDecimal("9999999999.99");


    private final IotPurchaseRepository purchaseRepository;
    private final IotPurchaseItemRepository purchaseItemRepository;
    private final IotComponentRepository componentRepository;
    private final IotStockMovementRepository stockMovementRepository;

    @Transactional
    public PurchaseResponse createPurchase(CreatePurchaseRequest request) {

        IotPurchase purchase = IotPurchase.builder()
                .purchaseDate(request.getPurchaseDate())
                .vendor(normalize(request.getVendor()))
                .orderReference(normalize(request.getOrderReference()))
                .notes(request.getNotes())
                .status(PurchaseStatus.DRAFT)
                .build();

        IotPurchase savedPurchase = purchaseRepository.save(purchase);

        List<IotPurchaseItem> items = request.getItems().stream()
                .map(itemRequest -> createPurchaseItem(savedPurchase, itemRequest))
                .toList();

        List<IotPurchaseItem> savedItems =
                purchaseItemRepository.saveAll(items);

        log.info("Created draft purchase {} with {} item(s)",
                savedPurchase.getId(), savedItems.size());
        return IotPurchaseMapper.toResponse(savedPurchase, savedItems);
    }

    public List<String> getStores() {
        return purchaseRepository.findDistinctVendors();
    }

    public PurchaseResponse getPurchase(Long id) {

        IotPurchase purchase = getPurchaseEntity(id);

        List<IotPurchaseItem> items =
                purchaseItemRepository.findByPurchaseId(id);

        return IotPurchaseMapper.toResponse(purchase, items);
    }

    public List<PurchaseResponse> getAllPurchases() {

        return purchaseRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        IotPurchase::getPurchaseDate).reversed())
                .map(purchase -> {
                    List<IotPurchaseItem> items =
                            purchaseItemRepository.findByPurchaseId(
                                    purchase.getId());

                    return IotPurchaseMapper.toResponse(purchase, items);
                })
                .toList();
    }

    @Transactional
    public PurchaseResponse completePurchase(Long id) {

        IotPurchase purchase = purchaseRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase with ID '" + id + "' not found."));

        if (purchase.getStatus() != PurchaseStatus.DRAFT) {
            throw new BadRequestException(
                    "Only draft purchases can be completed.");
        }

        List<IotPurchaseItem> items =
                purchaseItemRepository.findByPurchaseId(id);

        if (items.isEmpty()) {
            throw new BadRequestException(
                    "Cannot complete a purchase without items.");
        }

        List<Long> componentIds = items.stream()
                .map(item -> item.getComponent().getId())
                .distinct()
                .sorted()
                .toList();

        List<IotComponent> lockedComponents = componentIds.stream()
                .map(componentId -> componentRepository
                        .findByIdForUpdate(componentId)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Component with ID '" + componentId
                                        + "' not found.")))
                .toList();

        for (IotPurchaseItem item : items) {

            IotComponent component = lockedComponents.stream()
                    .filter(c -> c.getId().equals(
                            item.getComponent().getId()))
                    .findFirst()
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Component not found."));

            if (!Boolean.TRUE.equals(component.getActive())) {
                throw new BadRequestException(
                        "Inactive component cannot be purchased: "
                                + component.getName());
            }

            if (stockMovementRepository.existsByPurchaseItemId(
                    item.getId())) {
                throw new BadRequestException(
                        "Stock movement already exists for purchase item ID '"
                                + item.getId() + "'.");
            }

            IotStockMovement movement = IotStockMovement.builder()
                    .component(component)
                    .purchaseItem(item)
                    .movementType(StockMovementType.PURCHASE)
                    .quantityChange(item.getStockQuantity())
                    .purpose("Purchase")
                    .notes("Purchase ID: " + purchase.getId())
                    .movementDate(LocalDateTime.now())
                    .build();

            stockMovementRepository.save(movement);
        }

        purchase.setStatus(PurchaseStatus.COMPLETED);
        purchase.setCompletedAt(LocalDateTime.now());

        IotPurchase completedPurchase =
                purchaseRepository.save(purchase);

        log.info("Completed purchase {} with {} item(s)",
                completedPurchase.getId(), items.size());
        return IotPurchaseMapper.toResponse(
                completedPurchase, items);
    }

    private IotPurchaseItem createPurchaseItem(
            IotPurchase purchase,
            PurchaseItemRequest request) {

        IotComponent component = componentRepository
                .findById(request.getComponentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Component with ID '" + request.getComponentId()
                                + "' not found."));

        if (!Boolean.TRUE.equals(component.getActive())) {
            throw new BadRequestException(
                    "Cannot purchase inactive component: "
                            + component.getName());
        }

        BigDecimal stockQuantity = request.getQuantity()
                .multiply(request.getConversionFactor())
                .setScale(STOCK_SCALE, RoundingMode.HALF_UP);

        if (stockQuantity.compareTo(MAX_STOCK_QUANTITY) > 0) {
            throw new BadRequestException(
                    "Calculated stock quantity exceeds the maximum supported value.");
        }

        if (stockQuantity.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(
                    "Calculated stock quantity must be greater than zero.");
        }

        BigDecimal lineTotal = request.getQuantity()
                .multiply(request.getUnitPrice())
                .setScale(MONEY_SCALE, RoundingMode.HALF_UP);

        if (lineTotal.compareTo(MAX_LINE_TOTAL) > 0) {
            throw new BadRequestException(
                    "Purchase item total exceeds the maximum supported value.");
        }

        return IotPurchaseItem.builder()
                .purchase(purchase)
                .component(component)
                .quantity(request.getQuantity())
                .purchaseUnit(request.getPurchaseUnit().trim())
                .conversionFactor(request.getConversionFactor())
                .stockQuantity(stockQuantity)
                .unitPrice(request.getUnitPrice())
                .lineTotal(lineTotal)
                .notes(request.getNotes())
                .build();
    }

    private IotPurchase getPurchaseEntity(Long id) {

        return purchaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Purchase with ID '" + id + "' not found."));
    }

    private String normalize(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}
