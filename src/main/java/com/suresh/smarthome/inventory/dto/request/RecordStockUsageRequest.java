package com.suresh.smarthome.inventory.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordStockUsageRequest {

    @NotNull(message = "Component ID is required")
    private Long componentId;

    @NotNull(message = "Quantity used is required")
    @DecimalMin(value = "0.001",
            message = "Quantity used must be greater than zero")
    @Digits(integer = 11, fraction = 3)
    private BigDecimal quantity;

    @NotBlank(message = "Purpose is required")
    @Size(max = 150)
    private String purpose;

    @Size(max = 150)
    private String projectName;

    @Size(max = 500)
    private String notes;
}
