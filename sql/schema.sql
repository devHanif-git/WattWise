-- WattWise Database Schema
-- Database: wattwise_db

CREATE DATABASE IF NOT EXISTS wattwise_db;
USE wattwise_db;

-- Table 1: PowerSettings
-- Stores the breaker/battery limit configuration
CREATE TABLE IF NOT EXISTS power_settings (
    id INT PRIMARY KEY AUTO_INCREMENT,
    max_load_watts INT NOT NULL DEFAULT 3000,
    cutoff_behavior ENUM('BLOCK', 'AUTO_SHUTDOWN') NOT NULL DEFAULT 'BLOCK',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table 2: Categories
-- Device priority for auto-shutdown logic
-- Priority: 1 = Critical (never auto-shutdown), 2 = High, 3 = Low (first to shutdown)
CREATE TABLE IF NOT EXISTS categories (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(50) NOT NULL UNIQUE,
    priority_level INT NOT NULL CHECK (priority_level BETWEEN 1 AND 3)
);

-- Table 3: Appliances
-- Main entity with soft delete support (is_active)
CREATE TABLE IF NOT EXISTS appliances (
    id INT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(20) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    base_watts INT NOT NULL,
    category_id INT NOT NULL,
    appliance_type ENUM('CONSTANT', 'VARIABLE') NOT NULL DEFAULT 'CONSTANT',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_on BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

-- Table 4: UsageLogs
-- History tracking for reports
CREATE TABLE IF NOT EXISTS usage_logs (
    id INT PRIMARY KEY AUTO_INCREMENT,
    appliance_id INT NOT NULL,
    timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    duration_minutes INT DEFAULT 0,
    watts_used DOUBLE DEFAULT 0,
    event_type ENUM('ON', 'OFF', 'AUTO_SHUTDOWN') NOT NULL,
    FOREIGN KEY (appliance_id) REFERENCES appliances(id)
);

-- Insert default power settings
INSERT INTO power_settings (max_load_watts, cutoff_behavior) VALUES (3000, 'BLOCK');

-- Insert default categories
INSERT INTO categories (name, priority_level) VALUES
    ('Critical', 1),
    ('High-Load', 2),
    ('Low-Load', 3);
