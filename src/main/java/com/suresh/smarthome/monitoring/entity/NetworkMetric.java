
package com.suresh.smarthome.monitoring.entity;

import com.suresh.smarthome.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "network_metrics")
@AttributeOverrides({ @AttributeOverride(name = "createdAt", column = @Column(name = "created_at")),
		@AttributeOverride(name = "updatedAt", column = @Column(name = "updated_at")) })
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NetworkMetric extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "interface_name", nullable = false, length = 100)
	private String interfaceName;

	@Column(name = "display_name", length = 255)
	private String displayName;

	@Column(name = "ipv4_addresses", length = 500)
	private String ipv4Addresses;

	@Column(name = "bytes_received")
	private Long bytesReceived;

	@Column(name = "bytes_sent")
	private Long bytesSent;

	@Column(name = "packets_received")
	private Long packetsReceived;

	@Column(name = "packets_sent")
	private Long packetsSent;

	@Column(name = "speed_bits_per_second")
	private Long speedBitsPerSecond;

	@Column(name = "download_bytes_per_second")
	private Double downloadBytesPerSecond;

	@Column(name = "upload_bytes_per_second")
	private Double uploadBytesPerSecond;
}
