package com.suresh.smarthome.activity.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.suresh.smarthome.activity.entity.Activity;
import org.springframework.data.domain.Pageable;

@Repository
public interface ActivityRepository extends JpaRepository<Activity, Long> {
	
	List<Activity> findAllByOrderByActivityTimeDesc(Pageable pageable);
	
	long deleteByActivityTimeBefore(LocalDateTime activityTime);

}