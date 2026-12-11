package com.suresh.smarthome.inventory.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.suresh.smarthome.inventory.entity.IotComponent;

import jakarta.persistence.LockModeType;

@Repository
public interface IotComponentRepository extends JpaRepository<IotComponent, Long> {

    Optional<IotComponent> findBySku(String sku);

    boolean existsBySku(String sku);

    List<IotComponent> findByCategoryAndActiveTrue(String category);

    List<IotComponent> findByActiveTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM IotComponent c WHERE c.id = :id")
    Optional<IotComponent> findByIdForUpdate(@Param("id") Long id);
}
