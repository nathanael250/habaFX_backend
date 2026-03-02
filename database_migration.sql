-- Migration script to add password column and update user roles
-- Run this script on your existing database

USE haba_fx_bm;

-- Step 1: Add password column to users table
-- Ignore error if column already exists
ALTER TABLE `users` 
ADD COLUMN `password` VARCHAR(255) NULL AFTER `email`;

-- Step 2: Convert existing lowercase role values to uppercase
-- This ensures compatibility with the new enum values
UPDATE `users` SET `role` = 'MANAGER' WHERE `role` = 'manager';
UPDATE `users` SET `role` = 'CASHIER' WHERE `role` = 'cashier';
UPDATE `users` SET `role` = 'AUDITOR' WHERE `role` = 'auditor';
UPDATE `users` SET `role` = 'MONITOR' WHERE `role` = 'admin'; -- Convert old 'admin' to 'MONITOR'

-- Step 3: Modify the enum to include new roles (uppercase only)
-- MySQL enum values are case-insensitive, so we only need uppercase
ALTER TABLE `users` 
MODIFY COLUMN `role` ENUM('SUPER_ADMIN','MONITOR','CASHIER','MANAGER','AUDITOR') NOT NULL;

-- Step 4: Insert Super Admin user (password will be hashed by the application)
-- Default password: Admin@123 (will be hashed on first login or by DataInitializer)
INSERT IGNORE INTO `users` (`name`, `email`, `password`, `role`, `is_active`, `created_at`, `updated_at`)
VALUES ('Super Administrator', 'superadmin@habafx.com', NULL, 'SUPER_ADMIN', 1, NOW(), NOW());

-- Note: The password will be set by the DataInitializer service on application startup
-- If you want to set it manually, you can use BCrypt to hash 'Admin@123' and update the record
