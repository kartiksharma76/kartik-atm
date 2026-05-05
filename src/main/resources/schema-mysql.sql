-- ============================================================
-- KartikATM Banking System — MySQL Setup Script
-- Run ONCE before starting the application
-- ============================================================

CREATE DATABASE IF NOT EXISTS kartikdb
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE kartikdb;

-- Spring JPA will auto-create all tables (ddl-auto=update)
-- This script ensures DB exists with proper charset.

-- Optional: Create a dedicated user
-- CREATE USER 'kartikuser'@'localhost' IDENTIFIED BY 'kartik@123';
-- GRANT ALL PRIVILEGES ON kartikdb.* TO 'kartikuser'@'localhost';
-- FLUSH PRIVILEGES;

-- Then update application.properties:
-- spring.datasource.username=kartikuser
-- spring.datasource.password=kartik@123
