package com.suresh.smarthome.inventory.dto.response;

import com.suresh.smarthome.inventory.enums.StockMovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StockMovementResponse {

    private Long id;
    private Long componentId;
    private String componentName;
    private Long purchaseItemId;
    private StockMovementType movementType;
    private BigDecimal quantityChange;
    private String purpose;
    private String projectName;
    private String notes;
    private LocalDateTime movementDate;
    private Long reversalOfId;
}
