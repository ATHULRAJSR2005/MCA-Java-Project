CREATE DATABASE IF NOT EXISTS courier_tracking
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE courier_tracking;

CREATE TABLE IF NOT EXISTS users (
    username VARCHAR(20) PRIMARY KEY,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS couriers (
    tracking_id VARCHAR(9) PRIMARY KEY,
    sender_name VARCHAR(50) NOT NULL,
    sender_address VARCHAR(500) NOT NULL,
    receiver_name VARCHAR(50) NOT NULL,
    receiver_address VARCHAR(500) NOT NULL,
    package_weight DECIMAL(7,2) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Booked',
    owner_username VARCHAR(20) NOT NULL DEFAULT 'admin',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- The application creates the default admin account on first deployment.
-- Default admin login: admin / admin123
