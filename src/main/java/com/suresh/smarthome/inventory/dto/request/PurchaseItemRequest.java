package com.suresh.smarthome.inventory.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import jakarta.validation.constraints.Digits;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseItemRequest {

    @NotNull(message = "Component ID is required")
    private Long componentId;

    @NotNull(message = "Purchase quantity is required")
    @DecimalMin(value = "0.001", message = "Quantity must be greater than zero")
    @Digits(integer = 11, fraction = 3)
    private BigDecimal quantity;

    @NotBlank(message = "Purchase unit is required")
    @Size(max = 30)
    private String purchaseUnit;

    @NotNull(message = "Conversion factor is required")
    @DecimalMin(value = "0.000001", message = "Conversion factor must be greater than zero")
    @Digits(integer = 8, fraction = 6)
    private BigDecimal conversionFactor;

    @NotNull(message = "Unit price is required")
    @DecimalMin(value = "0.0", message = "Unit price cannot be negative")
    @Digits(integer = 10, fraction = 2)
    private BigDecimal unitPrice;

    @Size(max = 500)
    private String notes;
}
