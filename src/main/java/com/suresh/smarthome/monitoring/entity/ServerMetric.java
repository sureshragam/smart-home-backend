
package com.suresh.smarthome.monitoring.entity;

import com.suresh.smarthome.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "server_metrics")
@AttributeOverrides({ @AttributeOverride(name = "createdAt", column = @Column(name = "created_at")),
		@AttributeOverride(name = "updatedAt", column = @Column(name = "updated_at")) })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServerMetric extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "cpu_usage_percent")
	private Double cpuUsagePercent;

	@Column(name = "used_memory_bytes")
	private Long usedMemoryBytes;

	@Column(name = "total_memory_bytes")
	private Long totalMemoryBytes;

	@Column(name = "used_disk_bytes")
	private Long usedDiskBytes;

	@Column(name = "total_disk_bytes")
	private Long totalDiskBytes;

	@Column(name = "cpu_temperature_celsius")
	private Double cpuTemperatureCelsius;
}
