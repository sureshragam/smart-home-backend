package com.suresh.smarthome.inventory.dto.request;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateComponentRequest {

    @NotBlank(message = "Component name is required")
    @Size(max = 150)
    private String name;

    @NotBlank(message = "Component category is required")
    @Size(max = 80)
    private String category;

    @Size(max = 100)
    private String sku;

    @Size(max = 120)
    private String manufacturer;

    private String description;

    @NotBlank(message = "Stock unit is required")
    @Size(max = 30)
    private String stockUnit;

    @DecimalMin(value = "0.0", message = "Minimum stock cannot be negative")
    private BigDecimal minimumStock;

    private Boolean active;
}
