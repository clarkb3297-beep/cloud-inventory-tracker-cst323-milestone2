-- Run once as a schema administrator in MySQL Workbench or mysql CLI.
-- No DROP statements: existing data is not deleted.
CREATE DATABASE IF NOT EXISTS cloud_inventory CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE cloud_inventory;
CREATE TABLE IF NOT EXISTS items (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    category VARCHAR(60) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    description VARCHAR(500),
    CONSTRAINT chk_quantity CHECK (quantity >= 0 AND quantity <= 1000000),
    CONSTRAINT chk_price CHECK (unit_price >= 0)
);
-- Create a dedicated account separately with a locally chosen strong password:
-- CREATE USER 'inventory_app'@'localhost' IDENTIFIED BY '<your password>';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON cloud_inventory.* TO 'inventory_app'@'localhost';
