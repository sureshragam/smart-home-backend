package com.suresh.smarthome.inventory.mapper;

import com.suresh.smarthome.inventory.dto.request.AddComponentRequest;
import com.suresh.smarthome.inventory.dto.response.ComponentResponse;
import com.suresh.smarthome.inventory.entity.IotComponent;

public final class IotComponentMapper {

    private IotComponentMapper() {
    }

    public static IotComponent toEntity(AddComponentRequest request) {
        return IotComponent.builder()
                .name(request.getName())
                .category(request.getCategory())
                .sku(request.getSku())
                .manufacturer(request.getManufacturer())
                .description(request.getDescription())
                .stockUnit(request.getStockUnit())
                .minimumStock(request.getMinimumStock() != null
                        ? request.getMinimumStock()
                        : java.math.BigDecimal.ZERO)
                .active(true)
                .build();
    }

    public static ComponentResponse toResponse(IotComponent component) {
        return ComponentResponse.builder()
                .id(component.getId())
                .name(component.getName())
                .category(component.getCategory())
                .sku(component.getSku())
                .manufacturer(component.getManufacturer())
                .description(component.getDescription())
                .stockUnit(component.getStockUnit())
                .minimumStock(component.getMinimumStock())
                .active(component.getActive())
                .build();
    }
}
