package com.suresh.smarthome.inventory.dto.response;

import com.suresh.smarthome.inventory.enums.PurchaseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PurchaseResponse {

    private Long id;
    private LocalDate purchaseDate;
    private String vendor;
    private String orderReference;
    private String notes;
    private PurchaseStatus status;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private String cancellationReason;
    private BigDecimal totalAmount;
    private List<PurchaseItemResponse> items;
}
