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
public class PurchaseItemResponse {

    private Long id;
    private Long componentId;
    private String componentName;
    private BigDecimal quantity;
    private String purchaseUnit;
    private BigDecimal conversionFactor;
    private BigDecimal stockQuantity;
    private BigDecimal unitPrice;
    private BigDecimal lineTotal;
    private String notes;
}
