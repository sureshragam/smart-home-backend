package com.suresh.smarthome.inventory.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.suresh.smarthome.inventory.entity.IotPurchase;
import com.suresh.smarthome.inventory.enums.PurchaseStatus;

import jakarta.persistence.LockModeType;

@Repository
public interface IotPurchaseRepository extends JpaRepository<IotPurchase, Long> {


    @Query("SELECT DISTINCT p.vendor FROM IotPurchase p "
            + "WHERE p.vendor IS NOT NULL AND TRIM(p.vendor) <> '' "
            + "ORDER BY p.vendor")
    List<String> findDistinctVendors();

    List<IotPurchase> findByStatus(PurchaseStatus status);

    List<IotPurchase> findByPurchaseDateBetween(
            LocalDate startDate,
            LocalDate endDate);

    List<IotPurchase> findByStatusAndPurchaseDateBetween(
            PurchaseStatus status,
            LocalDate startDate,
            LocalDate endDate);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM IotPurchase p WHERE p.id = :id")
    Optional<IotPurchase> findByIdForUpdate(@Param("id") Long id);
}
