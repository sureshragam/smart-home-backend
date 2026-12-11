package com.suresh.smarthome.monitoring.repository;

import com.suresh.smarthome.monitoring.entity.NetworkMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NetworkMetricRepository extends JpaRepository<NetworkMetric, Long> {
    List<NetworkMetric> findTop100ByOrderByCreatedAtDesc();
    List<NetworkMetric> findTop60ByInterfaceNameOrderByCreatedAtDesc(String interfaceName);
}
