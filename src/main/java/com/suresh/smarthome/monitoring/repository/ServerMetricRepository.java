package com.suresh.smarthome.monitoring.repository;

import com.suresh.smarthome.monitoring.entity.ServerMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServerMetricRepository extends JpaRepository<ServerMetric, Long> {
    List<ServerMetric> findTop60ByOrderByCreatedAtDesc();
}
