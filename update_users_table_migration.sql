 -- ========================================
-- Update Users Table for RBAC System
-- ========================================
-- This script updates the users table to support the new RBAC system
-- with is_super_admin flag and removes the legacy role enum column

-- Step 1: Add is_super_admin column if it doesn't exist
ALTER TABLE `users` 
ADD COLUMN IF NOT EXISTS `is_super_admin` TINYINT(1) NOT NULL DEFAULT 0 
COMMENT 'Super admin flag - grants all permissions';

-- Step 2: Set existing SUPER_ADMIN users to is_super_admin = 1
-- (Before removing the role column)
UPDATE `users` 
SET `is_super_admin` = 1 
WHERE `role` = 'SUPER_ADMIN';

-- Step 3: Add index for performance
CREATE INDEX IF NOT EXISTS `idx_is_super_admin` ON `users` (`is_super_admin`);

-- Step 4: Remove the legacy role column
-- Note: This will fail if there are foreign key constraints or if column doesn't exist
-- Run this after ensuring all code has been updated
ALTER TABLE `users` 
DROP COLUMN IF EXISTS `role`;

-- Step 5: Verify the changes
-- Run this to check:
-- SELECT id, name, email, is_super_admin, is_active FROM users;

