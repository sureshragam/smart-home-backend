
package com.suresh.smarthome.monitoring.entity;

import com.suresh.smarthome.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "network_latency_metrics")
@AttributeOverrides({ @AttributeOverride(name = "createdAt", column = @Column(name = "created_at")),
		@AttributeOverride(name = "updatedAt", column = @Column(name = "updated_at")) })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetworkLatencyMetric extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "target_name", nullable = false, length = 100)
	private String targetName;

	@Column(name = "address", nullable = false, length = 100)
	private String address;

	@Column(name = "average_latency_ms")
	private Double averageLatencyMs;

	@Column(name = "minimum_latency_ms")
	private Double minimumLatencyMs;

	@Column(name = "maximum_latency_ms")
	private Double maximumLatencyMs;

	@Column(name = "packet_loss_percent")
	private Double packetLossPercent;

	@Column(name = "measurement_available", nullable = false)
	private Boolean measurementAvailable;
}
