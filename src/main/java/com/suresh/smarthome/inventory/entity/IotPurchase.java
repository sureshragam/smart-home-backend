package com.suresh.smarthome.inventory.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.suresh.smarthome.common.entity.BaseEntity;
import com.suresh.smarthome.inventory.enums.PurchaseStatus;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "iot_purchases")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotPurchase extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "purchase_date", nullable = false)
    private LocalDate purchaseDate;

    @Column(length = 150)
    private String vendor;

    @Column(name = "order_reference", length = 100)
    private String orderReference;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PurchaseStatus status = PurchaseStatus.DRAFT;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;
}
