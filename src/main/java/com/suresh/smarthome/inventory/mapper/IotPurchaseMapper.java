package com.suresh.smarthome.inventory.mapper;

import java.math.BigDecimal;
import java.util.List;

import com.suresh.smarthome.inventory.dto.response.PurchaseItemResponse;
import com.suresh.smarthome.inventory.dto.response.PurchaseResponse;
import com.suresh.smarthome.inventory.entity.IotPurchase;
import com.suresh.smarthome.inventory.entity.IotPurchaseItem;

public final class IotPurchaseMapper {

    private IotPurchaseMapper() {
    }

    public static PurchaseItemResponse toItemResponse(IotPurchaseItem item) {

        return PurchaseItemResponse.builder()
                .id(item.getId())
                .componentId(item.getComponent().getId())
                .componentName(item.getComponent().getName())
                .quantity(item.getQuantity())
                .purchaseUnit(item.getPurchaseUnit())
                .conversionFactor(item.getConversionFactor())
                .stockQuantity(item.getStockQuantity())
                .unitPrice(item.getUnitPrice())
                .lineTotal(item.getLineTotal())
                .notes(item.getNotes())
                .build();
    }

    public static PurchaseResponse toResponse(
            IotPurchase purchase,
            List<IotPurchaseItem> items) {

        List<PurchaseItemResponse> itemResponses = items.stream()
                .map(IotPurchaseMapper::toItemResponse)
                .toList();

        BigDecimal totalAmount = items.stream()
                .map(IotPurchaseItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return PurchaseResponse.builder()
                .id(purchase.getId())
                .purchaseDate(purchase.getPurchaseDate())
                .vendor(purchase.getVendor())
                .orderReference(purchase.getOrderReference())
                .notes(purchase.getNotes())
                .status(purchase.getStatus())
                .completedAt(purchase.getCompletedAt())
                .cancelledAt(purchase.getCancelledAt())
                .cancellationReason(purchase.getCancellationReason())
                .totalAmount(totalAmount)
                .items(itemResponses)
                .build();
    }
}
