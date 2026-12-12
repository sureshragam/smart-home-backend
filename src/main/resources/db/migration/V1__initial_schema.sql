-- Initial schema for the Smart Home application.
-- Fresh databases: Flyway executes this migration as version 1.
-- Existing production databases: baseline at version 1; this migration is skipped.
-- Schema-only migration: no application data is inserted or modified.

CREATE TABLE `devices` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `device_code` varchar(255) NOT NULL,
  `firmware_version` varchar(255) DEFAULT NULL,
  `ip_address` varchar(255) DEFAULT NULL,
  `last_seen` datetime(6) DEFAULT NULL,
  `location` enum('BACK_DOOR','BALCONY','BATHROOM','BEDROOM','DINING_ROOM','FRONT_DOOR','GARAGE','GARDEN','HALL','KITCHEN','LIVING_ROOM','OFFICE') NOT NULL,
  `name` varchar(255) NOT NULL,
  `status` enum('OFFLINE','ONLINE') NOT NULL,
  `type` enum('ESP32','ESP32_CAM','ARDUINO_UNO','ARDUINO_NANO','RASPBERRY_PI','SMART_SWITCH','ANDROID_CAMERA') NOT NULL,
  `wifi_strength` int DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdelxn6d6q662wndbm0ecublmg` (`device_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `sensors` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `last_seen` datetime(6) DEFAULT NULL,
  `manufacturer` varchar(255) DEFAULT NULL,
  `model` varchar(255) DEFAULT NULL,
  `name` varchar(255) NOT NULL,
  `pin_number` int NOT NULL,
  `sensor_code` varchar(255) NOT NULL,
  `status` enum('ACTIVE','FAULTY','INACTIVE','OFFLINE') NOT NULL,
  `type` enum('PIR','REED_SWITCH','ULTRASONIC','BME280','BMP280','DHT22','AIR_QUALITY','GAS','SMOKE','WATER_LEAK','LIGHT','SOUND') NOT NULL,
  `device_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKdd7b5fxu6ns8r34qjvghhubn9` (`sensor_code`),
  KEY `FK834yqd4p6g9s2b6ufnba8bxrs` (`device_id`),
  CONSTRAINT `FK834yqd4p6g9s2b6ufnba8bxrs` FOREIGN KEY (`device_id`) REFERENCES `devices` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `activities` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `activity_time` datetime(6) NOT NULL,
  `message` varchar(255) NOT NULL,
  `title` varchar(255) NOT NULL,
  `type` enum('DEVICE_CONNECTED','DEVICE_DISCONNECTED','DEVICE_OFFLINE','DEVICE_ONLINE','MOTION_DETECTED','MOTION_STOPPED','SYSTEM_STARTED','SYSTEM_STOPPED') NOT NULL,
  `sensor_id` bigint DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKp69727n640uad0kgfllaigewb` (`sensor_id`),
  CONSTRAINT `FKp69727n640uad0kgfllaigewb` FOREIGN KEY (`sensor_id`) REFERENCES `sensors` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `camera_images` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `device_id` bigint NOT NULL,
  `captured_at` datetime(6) NOT NULL,
  `stored_at` datetime(6) NOT NULL,
  `file_path` varchar(500) NOT NULL,
  `file_size` bigint NOT NULL,
  `content_type` varchar(50) NOT NULL,
  `checksum` varchar(64) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_camera_image_device_captured` (`device_id`,`captured_at`),
  CONSTRAINT `fk_camera_images_device` FOREIGN KEY (`device_id`) REFERENCES `devices` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `sensor_readings` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `reading_time` datetime(6) NOT NULL,
  `reading_type` enum('TEMPERATURE','HUMIDITY','PRESSURE','AIR_QUALITY','DISTANCE','MOTION','DOOR_STATE','GAS_LEVEL','SMOKE_LEVEL','LIGHT_LEVEL','SOIL_MOISTURE','VOLTAGE','CURRENT','POWER','ENERGY','BATTERY','SIGNAL_STRENGTH') NOT NULL,
  `unit` enum('AMPERE','BOOLEAN','CELSIUS','CENTIMETER','HPA','KILOWATT_HOUR','LUX','PERCENT','PPM','VOLT','WATT') NOT NULL,
  `value` double NOT NULL,
  `sensor_id` bigint NOT NULL,
  PRIMARY KEY (`id`),
  KEY `FKd4ige1wwwq10mktsgk89fx30d` (`sensor_id`),
  KEY `idx_reading_type_time` (`reading_type`,`reading_time`),
  CONSTRAINT `FKd4ige1wwwq10mktsgk89fx30d` FOREIGN KEY (`sensor_id`) REFERENCES `sensors` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` enum('ROLE_ADMIN','ROLE_USER') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKofx66keruapi6vyqpv6f2or37` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `enabled` bit(1) NOT NULL,
  `first_name` varchar(255) NOT NULL,
  `last_name` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK6dotkott2kjsp8vw4d0m25fb7` (`email`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `user_roles` (
  `user_id` bigint NOT NULL,
  `role_id` bigint NOT NULL,
  PRIMARY KEY (`user_id`,`role_id`),
  KEY `FKh8ciramu9cc9q3qcqiv4ue8a6` (`role_id`),
  CONSTRAINT `FKh8ciramu9cc9q3qcqiv4ue8a6` FOREIGN KEY (`role_id`) REFERENCES `roles` (`id`),
  CONSTRAINT `FKhfh9dx7w3ubf1co1vdev94g3f` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `iot_components` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `category` varchar(80) NOT NULL,
  `sku` varchar(100) DEFAULT NULL,
  `manufacturer` varchar(120) DEFAULT NULL,
  `description` text,
  `stock_unit` varchar(30) NOT NULL,
  `minimum_stock` decimal(14,3) NOT NULL DEFAULT '0.000',
  `active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_iot_components_sku` (`sku`),
  KEY `idx_iot_components_name` (`name`),
  KEY `idx_iot_components_category_active` (`category`,`active`),
  CONSTRAINT `chk_iot_components_minimum_stock` CHECK ((`minimum_stock` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `iot_purchases` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `purchase_date` date NOT NULL,
  `vendor` varchar(150) DEFAULT NULL,
  `order_reference` varchar(100) DEFAULT NULL,
  `notes` text,
  `status` varchar(20) NOT NULL DEFAULT 'DRAFT',
  `completed_at` datetime(6) DEFAULT NULL,
  `cancelled_at` datetime(6) DEFAULT NULL,
  `cancellation_reason` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `idx_iot_purchases_purchase_date` (`purchase_date`),
  KEY `idx_iot_purchases_status_date` (`status`,`purchase_date`),
  CONSTRAINT `chk_iot_purchases_status` CHECK ((`status` in (_utf8mb4'DRAFT',_utf8mb4'COMPLETED',_utf8mb4'CANCELLED')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `iot_purchase_items` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `purchase_id` bigint NOT NULL,
  `component_id` bigint NOT NULL,
  `quantity` decimal(14,3) NOT NULL,
  `purchase_unit` varchar(30) NOT NULL,
  `conversion_factor` decimal(14,6) NOT NULL,
  `stock_quantity` decimal(14,3) NOT NULL,
  `unit_price` decimal(12,2) NOT NULL,
  `line_total` decimal(12,2) NOT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  KEY `idx_iot_purchase_items_purchase` (`purchase_id`),
  KEY `idx_iot_purchase_items_component` (`component_id`),
  CONSTRAINT `fk_iot_purchase_items_component` FOREIGN KEY (`component_id`) REFERENCES `iot_components` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_iot_purchase_items_purchase` FOREIGN KEY (`purchase_id`) REFERENCES `iot_purchases` (`id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `chk_iot_purchase_items_conversion` CHECK ((`conversion_factor` > 0)),
  CONSTRAINT `chk_iot_purchase_items_line_total` CHECK ((`line_total` >= 0)),
  CONSTRAINT `chk_iot_purchase_items_quantity` CHECK ((`quantity` > 0)),
  CONSTRAINT `chk_iot_purchase_items_stock_quantity` CHECK ((`stock_quantity` > 0)),
  CONSTRAINT `chk_iot_purchase_items_unit_price` CHECK ((`unit_price` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `iot_stock_movements` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `component_id` bigint NOT NULL,
  `purchase_item_id` bigint DEFAULT NULL,
  `movement_type` varchar(30) NOT NULL,
  `quantity_change` decimal(14,3) NOT NULL,
  `purpose` varchar(150) DEFAULT NULL,
  `project_name` varchar(150) DEFAULT NULL,
  `notes` varchar(500) DEFAULT NULL,
  `movement_date` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `reversal_of_id` bigint DEFAULT NULL,
  `created_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
  `updated_at` datetime(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_iot_stock_movements_purchase_item` (`purchase_item_id`),
  UNIQUE KEY `uq_iot_stock_movements_reversal` (`reversal_of_id`),
  KEY `idx_iot_stock_movements_component_date` (`component_id`,`movement_date`),
  KEY `idx_iot_stock_movements_type_date` (`movement_type`,`movement_date`),
  KEY `idx_iot_stock_movements_project_date` (`project_name`,`movement_date`),
  CONSTRAINT `fk_iot_stock_movements_component` FOREIGN KEY (`component_id`) REFERENCES `iot_components` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_iot_stock_movements_purchase_item` FOREIGN KEY (`purchase_item_id`) REFERENCES `iot_purchase_items` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_iot_stock_movements_reversal` FOREIGN KEY (`reversal_of_id`) REFERENCES `iot_stock_movements` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_iot_stock_movements_type_quantity` CHECK ((((`movement_type` = _utf8mb4'PURCHASE') and (`quantity_change` > 0) and (`purchase_item_id` is not null) and (`reversal_of_id` is null)) or ((`movement_type` = _utf8mb4'USAGE') and (`quantity_change` < 0) and (`purchase_item_id` is null) and (`reversal_of_id` is null)) or ((`movement_type` = _utf8mb4'ADJUSTMENT') and (`quantity_change` <> 0) and (`purchase_item_id` is null) and (`reversal_of_id` is null)) or ((`movement_type` = _utf8mb4'RETURN_TO_STOCK') and (`quantity_change` > 0) and (`purchase_item_id` is null) and (`reversal_of_id` is null)) or ((`movement_type` = _utf8mb4'REVERSAL') and (`quantity_change` <> 0) and (`purchase_item_id` is null) and (`reversal_of_id` is not null))))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `health_metrics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `label` varchar(255) NOT NULL,
  `status` enum('CRITICAL','HEALTHY','WARNING') NOT NULL,
  `value` varchar(255) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `network_latency_metrics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `target_name` varchar(100) NOT NULL,
  `address` varchar(100) NOT NULL,
  `average_latency_ms` double DEFAULT NULL,
  `minimum_latency_ms` double DEFAULT NULL,
  `maximum_latency_ms` double DEFAULT NULL,
  `packet_loss_percent` double DEFAULT NULL,
  `measurement_available` tinyint(1) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_latency_metrics_created_at` (`created_at`),
  KEY `idx_latency_target_created` (`target_name`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `network_metrics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `interface_name` varchar(100) NOT NULL,
  `display_name` varchar(255) DEFAULT NULL,
  `ipv4_addresses` varchar(500) DEFAULT NULL,
  `bytes_received` bigint DEFAULT NULL,
  `bytes_sent` bigint DEFAULT NULL,
  `packets_received` bigint DEFAULT NULL,
  `packets_sent` bigint DEFAULT NULL,
  `speed_bits_per_second` bigint DEFAULT NULL,
  `download_bytes_per_second` double DEFAULT NULL,
  `upload_bytes_per_second` double DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_network_metrics_created_at` (`created_at`),
  KEY `idx_network_interface_created` (`interface_name`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `notifications` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `device_code` varchar(100) NOT NULL,
  `message` varchar(500) NOT NULL,
  `notification_time` datetime(6) NOT NULL,
  `priority` enum('CRITICAL','HIGH','LOW','MEDIUM') NOT NULL,
  `sensor_code` varchar(100) DEFAULT NULL,
  `source` varchar(100) DEFAULT NULL,
  `status` enum('ARCHIVED','READ','UNREAD') NOT NULL,
  `title` varchar(150) NOT NULL,
  `type` enum('CAMERA','DEVICE','DOOR','ENERGY','GAS','HUMIDITY','MOTION','PRESSURE','SMOKE','SYSTEM','TEMPERATURE','WATER_LEAK') NOT NULL,
  `unit` enum('AMPERE','BOOLEAN','CELSIUS','CENTIMETER','HPA','KILOWATT_HOUR','LUX','PERCENT','PPM','VOLT','WATT') DEFAULT NULL,
  `value` double DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `server_metrics` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `cpu_usage_percent` double DEFAULT NULL,
  `used_memory_bytes` bigint DEFAULT NULL,
  `total_memory_bytes` bigint DEFAULT NULL,
  `used_disk_bytes` bigint DEFAULT NULL,
  `total_disk_bytes` bigint DEFAULT NULL,
  `cpu_temperature_celsius` double DEFAULT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_server_metrics_created_at` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
