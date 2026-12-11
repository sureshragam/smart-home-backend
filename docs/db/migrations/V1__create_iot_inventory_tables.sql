-- V1: Create IoT inventory and expense-tracking tables.
-- Target: MySQL 8.4 / InnoDB
-- This file is a migration script only. It has NOT been executed.
--
-- Application rules that must be enforced in the service layer:
-- 1. A purchase creates PURCHASE movements only when the purchase is completed.
-- 2. Stock must never become negative. Lock the component row (SELECT ... FOR UPDATE)
--    before checking the current balance and inserting a stock movement.
-- 3. stock_quantity = quantity * conversion_factor, rounded to the stock-unit precision.
-- 4. line_total = quantity * unit_price, rounded to 2 decimal places.
-- 5. A REVERSAL must have the same component as its source movement and the exact
--    opposite quantity_change. The unique reversal_of_id prevents double reversal.
-- 6. Completed purchases must not be edited in place; cancel/reverse and re-enter.

CREATE TABLE iot_components (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(150) NOT NULL,
    category VARCHAR(80) NOT NULL,
    sku VARCHAR(100) NULL,
    manufacturer VARCHAR(120) NULL,
    description TEXT NULL,
    stock_unit VARCHAR(30) NOT NULL,
    minimum_stock DECIMAL(14,3) NOT NULL DEFAULT 0.000,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_iot_components PRIMARY KEY (id),
    CONSTRAINT uq_iot_components_sku UNIQUE (sku),
    CONSTRAINT chk_iot_components_minimum_stock CHECK (minimum_stock >= 0),

    INDEX idx_iot_components_name (name),
    INDEX idx_iot_components_category_active (category, active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE iot_purchases (
    id BIGINT NOT NULL AUTO_INCREMENT,
    purchase_date DATE NOT NULL,
    vendor VARCHAR(150) NULL,
    order_reference VARCHAR(100) NULL,
    notes TEXT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    completed_at DATETIME(6) NULL,
    cancelled_at DATETIME(6) NULL,
    cancellation_reason VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_iot_purchases PRIMARY KEY (id),
    CONSTRAINT chk_iot_purchases_status
        CHECK (status IN ('DRAFT', 'COMPLETED', 'CANCELLED')),

    INDEX idx_iot_purchases_purchase_date (purchase_date),
    INDEX idx_iot_purchases_status_date (status, purchase_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE iot_purchase_items (
    id BIGINT NOT NULL AUTO_INCREMENT,
    purchase_id BIGINT NOT NULL,
    component_id BIGINT NOT NULL,
    quantity DECIMAL(14,3) NOT NULL,
    purchase_unit VARCHAR(30) NOT NULL,
    conversion_factor DECIMAL(14,6) NOT NULL,
    stock_quantity DECIMAL(14,3) NOT NULL,
    unit_price DECIMAL(12,2) NOT NULL,
    line_total DECIMAL(12,2) NOT NULL,
    notes VARCHAR(500) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_iot_purchase_items PRIMARY KEY (id),
    CONSTRAINT chk_iot_purchase_items_quantity CHECK (quantity > 0),
    CONSTRAINT chk_iot_purchase_items_conversion CHECK (conversion_factor > 0),
    CONSTRAINT chk_iot_purchase_items_stock_quantity CHECK (stock_quantity > 0),
    CONSTRAINT chk_iot_purchase_items_unit_price CHECK (unit_price >= 0),
    CONSTRAINT chk_iot_purchase_items_line_total CHECK (line_total >= 0),

    CONSTRAINT fk_iot_purchase_items_purchase
        FOREIGN KEY (purchase_id) REFERENCES iot_purchases (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_iot_purchase_items_component
        FOREIGN KEY (component_id) REFERENCES iot_components (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,

    INDEX idx_iot_purchase_items_purchase (purchase_id),
    INDEX idx_iot_purchase_items_component (component_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;


CREATE TABLE iot_stock_movements (
    id BIGINT NOT NULL AUTO_INCREMENT,
    component_id BIGINT NOT NULL,
    purchase_item_id BIGINT NULL,
    movement_type VARCHAR(30) NOT NULL,
    quantity_change DECIMAL(14,3) NOT NULL,
    purpose VARCHAR(150) NULL,
    project_name VARCHAR(150) NULL,
    notes VARCHAR(500) NULL,
    movement_date DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    reversal_of_id BIGINT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

    CONSTRAINT pk_iot_stock_movements PRIMARY KEY (id),
    CONSTRAINT uq_iot_stock_movements_purchase_item UNIQUE (purchase_item_id),
    CONSTRAINT uq_iot_stock_movements_reversal UNIQUE (reversal_of_id),

    CONSTRAINT chk_iot_stock_movements_type_quantity CHECK (
        (movement_type = 'PURCHASE'
            AND quantity_change > 0
            AND purchase_item_id IS NOT NULL
            AND reversal_of_id IS NULL)
        OR
        (movement_type = 'USAGE'
            AND quantity_change < 0
            AND purchase_item_id IS NULL
            AND reversal_of_id IS NULL)
        OR
        (movement_type = 'ADJUSTMENT'
            AND quantity_change <> 0
            AND purchase_item_id IS NULL
            AND reversal_of_id IS NULL)
        OR
        (movement_type = 'RETURN_TO_STOCK'
            AND quantity_change > 0
            AND purchase_item_id IS NULL
            AND reversal_of_id IS NULL)
        OR
        (movement_type = 'REVERSAL'
            AND quantity_change <> 0
            AND purchase_item_id IS NULL
            AND reversal_of_id IS NOT NULL)
    ),

    CONSTRAINT fk_iot_stock_movements_component
        FOREIGN KEY (component_id) REFERENCES iot_components (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_iot_stock_movements_purchase_item
        FOREIGN KEY (purchase_item_id) REFERENCES iot_purchase_items (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_iot_stock_movements_reversal
        FOREIGN KEY (reversal_of_id) REFERENCES iot_stock_movements (id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,

    INDEX idx_iot_stock_movements_component_date (component_id, movement_date),
    INDEX idx_iot_stock_movements_type_date (movement_type, movement_date),
    INDEX idx_iot_stock_movements_project_date (project_name, movement_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
