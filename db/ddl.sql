-- =====================================================================================
-- Restaurant Chain Management Dashboard
-- MySQL 8.x DDL Schema
--
-- This schema is DBA-owned. Spring Boot JPA is configured with
-- spring.jpa.hibernate.ddl-auto=validate — Hibernate will NEVER create, alter,
-- or drop these tables. Run this script (and seed.sql) manually / via your
-- migration pipeline before starting the application.
--
-- Target engine: InnoDB, utf8mb4, MySQL 8.0+
-- =====================================================================================

CREATE DATABASE IF NOT EXISTS restaurant_chain_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE restaurant_chain_db;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =====================================================================================
-- Drop tables (idempotent re-run support for lower environments only)
-- =====================================================================================
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS customer_order;
DROP TABLE IF EXISTS inventory_item;
DROP TABLE IF EXISTS daily_sales_summary;
DROP TABLE IF EXISTS menu_item;
DROP TABLE IF EXISTS menu_category;
DROP TABLE IF EXISTS employee;
DROP TABLE IF EXISTS restaurant;
DROP TABLE IF EXISTS region;

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================================
-- region
-- =====================================================================================
CREATE TABLE region (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(100)    NOT NULL,
    code            VARCHAR(10)     NOT NULL,
    time_zone       VARCHAR(50)     NOT NULL DEFAULT 'America/New_York',
    created_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_region_code UNIQUE (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =====================================================================================
-- restaurant
-- =====================================================================================
CREATE TABLE restaurant (
    id                      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    region_id               BIGINT UNSIGNED NOT NULL,
    name                    VARCHAR(150)    NOT NULL,
    code                    VARCHAR(20)     NOT NULL,
    address_line1           VARCHAR(150)    NOT NULL,
    city                    VARCHAR(100)    NOT NULL,
    state                   VARCHAR(2)      NOT NULL,
    zip_code                VARCHAR(10)     NOT NULL,
    phone                   VARCHAR(20)     NULL,
    status                  VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    opened_date             DATE            NOT NULL,
    seating_capacity        INT             NOT NULL DEFAULT 0,
    manager_employee_id     BIGINT UNSIGNED NULL,
    created_at              DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_restaurant_code UNIQUE (code),
    CONSTRAINT fk_restaurant_region FOREIGN KEY (region_id) REFERENCES region (id),
    CONSTRAINT ck_restaurant_status CHECK (status IN ('ACTIVE','CLOSED','RENOVATING','PENDING_OPEN'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_restaurant_region ON restaurant (region_id);
CREATE INDEX idx_restaurant_status ON restaurant (status);
CREATE INDEX idx_restaurant_city_state ON restaurant (city, state);

-- =====================================================================================
-- employee
-- =====================================================================================
CREATE TABLE employee (
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    restaurant_id       BIGINT UNSIGNED NOT NULL,
    first_name          VARCHAR(60)     NOT NULL,
    last_name           VARCHAR(60)     NOT NULL,
    email               VARCHAR(150)    NOT NULL,
    phone               VARCHAR(20)     NULL,
    job_role            VARCHAR(30)     NOT NULL,
    hire_date           DATE            NOT NULL,
    hourly_rate         DECIMAL(8,2)    NOT NULL,
    active              TINYINT(1)      NOT NULL DEFAULT 1,
    keycloak_user_id    VARCHAR(64)     NULL,
    created_at          DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at          DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_employee_email UNIQUE (email),
    CONSTRAINT fk_employee_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurant (id),
    CONSTRAINT ck_employee_role CHECK (job_role IN
        ('GENERAL_MANAGER','ASSISTANT_MANAGER','SHIFT_LEAD','SERVER','COOK','HOST','CASHIER','DELIVERY_DRIVER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_employee_restaurant ON employee (restaurant_id);
CREATE INDEX idx_employee_role ON employee (job_role);
CREATE INDEX idx_employee_active ON employee (active);

-- Now that employee exists, add the FK from restaurant -> employee (manager)
ALTER TABLE restaurant
    ADD CONSTRAINT fk_restaurant_manager FOREIGN KEY (manager_employee_id) REFERENCES employee (id);

-- =====================================================================================
-- menu_category
-- =====================================================================================
CREATE TABLE menu_category (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(80)     NOT NULL,
    display_order   INT             NOT NULL DEFAULT 0,
    created_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_menu_category_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- =====================================================================================
-- menu_item
-- =====================================================================================
CREATE TABLE menu_item (
    id              BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    category_id     BIGINT UNSIGNED NOT NULL,
    name            VARCHAR(120)    NOT NULL,
    description     VARCHAR(500)    NULL,
    price           DECIMAL(8,2)    NOT NULL,
    cost            DECIMAL(8,2)    NOT NULL,
    active          TINYINT(1)      NOT NULL DEFAULT 1,
    calories        INT             NULL,
    image_url       VARCHAR(300)    NULL,
    created_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at      DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_menu_item_category FOREIGN KEY (category_id) REFERENCES menu_category (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_menu_item_category ON menu_item (category_id);
CREATE INDEX idx_menu_item_active ON menu_item (active);

-- =====================================================================================
-- customer_order
-- =====================================================================================
CREATE TABLE customer_order (
    id                      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    restaurant_id           BIGINT UNSIGNED NOT NULL,
    order_number            VARCHAR(30)     NOT NULL,
    order_type              VARCHAR(20)     NOT NULL,
    status                  VARCHAR(20)     NOT NULL,
    order_time              DATETIME(6)     NOT NULL,
    subtotal_amount         DECIMAL(10,2)   NOT NULL,
    tax_amount              DECIMAL(10,2)   NOT NULL DEFAULT 0,
    discount_amount         DECIMAL(10,2)   NOT NULL DEFAULT 0,
    total_amount            DECIMAL(10,2)   NOT NULL,
    payment_method          VARCHAR(20)     NOT NULL,
    server_employee_id      BIGINT UNSIGNED NULL,
    customer_name           VARCHAR(120)    NULL,
    customer_email          VARCHAR(150)    NULL,
    created_at              DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_order_number UNIQUE (order_number),
    CONSTRAINT fk_order_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurant (id),
    CONSTRAINT fk_order_server_employee FOREIGN KEY (server_employee_id) REFERENCES employee (id),
    CONSTRAINT ck_order_type CHECK (order_type IN ('DINE_IN','TAKEOUT','DELIVERY','CATERING')),
    CONSTRAINT ck_order_status CHECK (status IN ('OPEN','IN_PROGRESS','COMPLETED','CANCELLED','REFUNDED')),
    CONSTRAINT ck_order_payment_method CHECK (payment_method IN ('CASH','CREDIT_CARD','DEBIT_CARD','MOBILE_WALLET','GIFT_CARD'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_order_restaurant ON customer_order (restaurant_id);
CREATE INDEX idx_order_time ON customer_order (order_time);
CREATE INDEX idx_order_status ON customer_order (status);
CREATE INDEX idx_order_restaurant_time ON customer_order (restaurant_id, order_time);

-- =====================================================================================
-- order_item
-- =====================================================================================
CREATE TABLE order_item (
    id                      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    order_id                BIGINT UNSIGNED NOT NULL,
    menu_item_id            BIGINT UNSIGNED NOT NULL,
    quantity                INT             NOT NULL,
    unit_price              DECIMAL(8,2)    NOT NULL,
    line_total              DECIMAL(10,2)   NOT NULL,
    special_instructions    VARCHAR(300)    NULL,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES customer_order (id) ON DELETE CASCADE,
    CONSTRAINT fk_order_item_menu_item FOREIGN KEY (menu_item_id) REFERENCES menu_item (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_order_item_order ON order_item (order_id);
CREATE INDEX idx_order_item_menu_item ON order_item (menu_item_id);

-- =====================================================================================
-- inventory_item
-- =====================================================================================
CREATE TABLE inventory_item (
    id                      BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    restaurant_id           BIGINT UNSIGNED NOT NULL,
    item_name               VARCHAR(120)    NOT NULL,
    category                VARCHAR(50)     NOT NULL,
    unit_of_measure         VARCHAR(20)     NOT NULL,
    quantity_on_hand        DECIMAL(10,2)   NOT NULL DEFAULT 0,
    reorder_threshold       DECIMAL(10,2)   NOT NULL DEFAULT 0,
    unit_cost               DECIMAL(8,2)    NOT NULL,
    supplier_name           VARCHAR(120)    NOT NULL,
    last_restocked_date     DATE            NULL,
    created_at              DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT fk_inventory_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_inventory_restaurant ON inventory_item (restaurant_id);
CREATE INDEX idx_inventory_category ON inventory_item (category);
-- Supports "below reorder threshold" dashboard widget efficiently
CREATE INDEX idx_inventory_qty_threshold ON inventory_item (restaurant_id, quantity_on_hand, reorder_threshold);

-- =====================================================================================
-- daily_sales_summary  (pre-aggregated rollup table that powers the graphics dashboards)
-- =====================================================================================
CREATE TABLE daily_sales_summary (
    id                  BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY,
    restaurant_id       BIGINT UNSIGNED NOT NULL,
    business_date       DATE            NOT NULL,
    gross_revenue       DECIMAL(12,2)   NOT NULL DEFAULT 0,
    net_revenue         DECIMAL(12,2)   NOT NULL DEFAULT 0,
    total_orders        INT             NOT NULL DEFAULT 0,
    total_customers     INT             NOT NULL DEFAULT 0,
    avg_ticket          DECIMAL(8,2)    NOT NULL DEFAULT 0,
    labor_cost          DECIMAL(10,2)   NOT NULL DEFAULT 0,
    food_cost           DECIMAL(10,2)   NOT NULL DEFAULT 0,
    created_at          DATETIME(6)     NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT uq_sales_summary_restaurant_date UNIQUE (restaurant_id, business_date),
    CONSTRAINT fk_sales_summary_restaurant FOREIGN KEY (restaurant_id) REFERENCES restaurant (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE INDEX idx_sales_summary_date ON daily_sales_summary (business_date);
CREATE INDEX idx_sales_summary_restaurant_date ON daily_sales_summary (restaurant_id, business_date);

-- =====================================================================================
-- End of DDL
-- =====================================================================================
