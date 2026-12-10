-- Laundry Shop Management System Database Schema
-- Run this script in MySQL to create the database and tables

CREATE DATABASE IF NOT EXISTS laundry_shop;
USE laundry_shop;

-- Users table for authentication
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'STAFF') NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    account_status ENUM('PENDING', 'ACTIVE', 'REJECTED', 'DEACTIVATED') NOT NULL DEFAULT 'ACTIVE',
    reviewed_by INT NULL,
    reviewed_at TIMESTAMP NULL DEFAULT NULL,
    review_note VARCHAR(255) NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY username (username),
    KEY idx_users_account_status (account_status),
    KEY idx_users_reviewed_by (reviewed_by),
    CONSTRAINT chk_users_is_active CHECK (is_active IN (0, 1)),
    CONSTRAINT fk_users_reviewed_by FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
);

-- Customers table
CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact VARCHAR(20),
    address VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Orders table
CREATE TABLE IF NOT EXISTS orders (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_id INT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    weight DECIMAL(10,2) NOT NULL,
    service VARCHAR(50) NOT NULL,
    addons VARCHAR(255),
    status VARCHAR(20) DEFAULT 'Pending',
    weight_cost DECIMAL(10,2) DEFAULT 0,
    addon_cost DECIMAL(10,2) DEFAULT 0,
    total_amount DECIMAL(10,2) DEFAULT 0,
    payment_status VARCHAR(20) DEFAULT 'Unpaid',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_orders_customer_id FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Legacy plaintext seed credentials; replace with hashed credentials after approval.
INSERT INTO users (username, password, role, is_active, account_status)
VALUES ('admin', 'admin', 'ADMIN', 1, 'ACTIVE');
INSERT INTO users (username, password, role, is_active, account_status)
VALUES ('staff1', '1234', 'STAFF', 1, 'ACTIVE');

-- Sample Customers
INSERT INTO customers (name, contact, address) VALUES 
('Maria Santos', '09171234567', 'Brgy. San Jose, Quezon City'),
('Juan Dela Cruz', '09189876543', '123 Rizal St, Manila'),
('Ana Reyes', '09201112233', '45 Mabini Ave, Makati'),
('Pedro Garcia', '09153334455', 'Blk 7 Lot 3, Taguig'),
('Rosa Mendoza', '09166667788', '78 Bonifacio St, Pasig'),
('Carlos Tan', '09277778899', '12 Katipunan Rd, QC'),
('Liza Fernandez', '09188889900', '56 Aguinaldo St, Cavite'),
('Mark Villanueva', '09199990011', '90 Luna St, Caloocan'),
('Jenny Cruz', '09211112244', 'Brgy. Poblacion, Mandaluyong'),
('Roberto Lim', '09162223355', '34 Roxas Blvd, Paranaque');

-- Sample Orders (various statuses and services)
INSERT INTO orders (customer_id, customer_name, weight, service, addons, status, weight_cost, addon_cost, total_amount, payment_status, created_at) VALUES
(1, 'Maria Santos', 5.0, 'Wash & Dry', 'Fabcon', 'Claimed', 250.00, 20.00, 270.00, 'Paid', NOW() - INTERVAL 5 DAY),
(2, 'Juan Dela Cruz', 3.0, 'Regular Wash', '', 'Claimed', 90.00, 0.00, 90.00, 'Paid', NOW() - INTERVAL 4 DAY),
(3, 'Ana Reyes', 7.0, 'Wash & Dry', 'Fabcon,Bleach', 'Claimed', 350.00, 50.00, 400.00, 'Paid', NOW() - INTERVAL 3 DAY),
(4, 'Pedro Garcia', 2.5, 'Delicate', 'Fabcon', 'Ready', 150.00, 20.00, 170.00, 'Unpaid', NOW() - INTERVAL 2 DAY),
(5, 'Rosa Mendoza', 4.0, 'Comforter / Blanket', '', 'Drying', 320.00, 0.00, 320.00, 'Unpaid', NOW() - INTERVAL 1 DAY),
(6, 'Carlos Tan', 6.0, 'Wash & Dry', 'Fabcon,Extra Rinse', 'Washing', 300.00, 45.00, 345.00, 'Unpaid', NOW()),
(7, 'Liza Fernandez', 3.5, 'Rush Service', 'Fabcon', 'Pending', 245.00, 20.00, 265.00, 'Unpaid', NOW()),
(8, 'Mark Villanueva', 8.0, 'Wash & Dry', 'Bleach', 'Pending', 400.00, 30.00, 430.00, 'Unpaid', NOW()),
(9, 'Jenny Cruz', 2.0, 'Dry Clean', '', 'Pending', 180.00, 0.00, 180.00, 'Unpaid', NOW()),
(1, 'Maria Santos', 4.0, 'Regular Wash', 'Fabcon', 'Washing', 120.00, 20.00, 140.00, 'Unpaid', NOW()),
(2, 'Juan Dela Cruz', 5.5, 'Wash & Dry', 'Extra Rinse', 'Drying', 275.00, 25.00, 300.00, 'Unpaid', NOW()),
(10, 'Roberto Lim', 3.0, 'Delicate', 'Fabcon,Bleach', 'Ready', 180.00, 50.00, 230.00, 'Paid', NOW());
