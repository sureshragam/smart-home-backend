
package com.suresh.smarthome.camera.entity;

import java.time.LocalDateTime;

import com.suresh.smarthome.common.entity.BaseEntity;
import com.suresh.smarthome.device.entity.Device;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "camera_images", indexes = {
		@Index(name = "idx_camera_image_device_captured", columnList = "device_id, captured_at") })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CameraImage extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "device_id", nullable = false)
	private Device device;

	@Column(name = "captured_at", nullable = false)
	private LocalDateTime capturedAt;

	@Column(name = "stored_at", nullable = false)
	private LocalDateTime storedAt;

	@Column(name = "file_path", nullable = false, length = 500)
	private String filePath;

	@Column(name = "file_size", nullable = false)
	private Long fileSize;

	@Column(name = "content_type", nullable = false, length = 50)
	private String contentType;

	@Column(name = "checksum", nullable = false, length = 64)
	private String checksum;
}
