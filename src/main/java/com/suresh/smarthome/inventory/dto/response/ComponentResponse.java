package com.suresh.smarthome.inventory.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ComponentResponse {

    private Long id;
    private String name;
    private String category;
    private String sku;
    private String manufacturer;
    private String description;
    private String stockUnit;
    private BigDecimal minimumStock;
    private BigDecimal currentStock;
    private Boolean lowStock;
    private Boolean active;
}
