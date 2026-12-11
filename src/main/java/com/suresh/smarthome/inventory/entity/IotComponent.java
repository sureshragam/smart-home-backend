package com.suresh.smarthome.inventory.entity;

import java.math.BigDecimal;

import com.suresh.smarthome.common.entity.BaseEntity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "iot_components")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IotComponent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(length = 100, unique = true)
    private String sku;

    @Column(length = 120)
    private String manufacturer;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "stock_unit", nullable = false, length = 30)
    private String stockUnit;

    @Builder.Default
    @Column(name = "minimum_stock", nullable = false, precision = 14, scale = 3)
    private BigDecimal minimumStock = BigDecimal.ZERO;

    @Builder.Default
    @Column(nullable = false)
    private Boolean active = true;
}
