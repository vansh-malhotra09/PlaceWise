-- ============================================================================
-- PlaceWise Database Creation Script
-- Smart Student Placement & Eligibility Management System
-- File: 01_create_database.sql
-- Description: Creates the main database with proper character set and collation
-- ============================================================================

-- Drop existing database if it exists (use with caution in production)
DROP DATABASE IF EXISTS placewise_db;

-- Create database with UTF-8 support for international characters
CREATE DATABASE placewise_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE placewise_db;

-- Grant privileges (adjust user as needed for your environment)
-- GRANT ALL PRIVILEGES ON placewise_db.* TO 'root'@'localhost';
-- GRANT ALL PRIVILEGES ON placewise_db.* TO 'placewise_app'@'localhost';
-- FLUSH PRIVILEGES;

SELECT 'Database placewise_db created successfully!' AS status;
