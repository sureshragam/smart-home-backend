package com.suresh.smarthome.inventory.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.suresh.smarthome.inventory.entity.IotPurchaseItem;

@Repository
public interface IotPurchaseItemRepository
        extends JpaRepository<IotPurchaseItem, Long> {

    List<IotPurchaseItem> findByPurchaseId(Long purchaseId);

    List<IotPurchaseItem> findByComponentId(Long componentId);
}
