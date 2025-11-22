-- setup_database.sql
-- Run this script in MySQL to create the database
-- Execute: mysql -u root -p < setup_database.sql

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS shuttle_management;

-- Use the database
USE shuttle_management;

-- Show success message
SELECT 'Database shuttle_management created successfully!' AS message;