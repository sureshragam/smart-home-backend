package com.suresh.smarthome.monitoring.repository;

import com.suresh.smarthome.monitoring.entity.NetworkLatencyMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NetworkLatencyMetricRepository extends JpaRepository<NetworkLatencyMetric, Long> {
    List<NetworkLatencyMetric> findTop60ByTargetNameOrderByCreatedAtDesc(String targetName);
    List<NetworkLatencyMetric> findTop100ByOrderByCreatedAtDesc();
}
