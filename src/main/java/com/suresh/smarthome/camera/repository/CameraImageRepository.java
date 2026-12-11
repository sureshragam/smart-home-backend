
package com.suresh.smarthome.camera.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.suresh.smarthome.camera.entity.CameraImage;
import com.suresh.smarthome.device.entity.Device;

@Repository
public interface CameraImageRepository extends JpaRepository<CameraImage, Long> {

	Page<CameraImage> findByDeviceOrderByCapturedAtDesc(Device device, Pageable pageable);

	List<CameraImage> findTop20ByDeviceOrderByCapturedAtDesc(Device device);

	long countByDevice(Device device);
}
