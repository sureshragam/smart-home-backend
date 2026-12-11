package com.suresh.smarthome.inventory.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.suresh.smarthome.inventory.entity.IotStockMovement;

@Repository
public interface IotStockMovementRepository
        extends JpaRepository<IotStockMovement, Long> {

    List<IotStockMovement> findByComponentIdOrderByMovementDateDesc(Long componentId);

    List<IotStockMovement> findByProjectNameOrderByMovementDateDesc(String projectName);

    @Query("""
            SELECT COALESCE(SUM(m.quantityChange), 0)
            FROM IotStockMovement m
            WHERE m.component.id = :componentId
            """)
    BigDecimal calculateCurrentStock(@Param("componentId") Long componentId);

    boolean existsByPurchaseItemId(Long purchaseItemId);

    boolean existsByReversalOfId(Long reversalOfId);
}
