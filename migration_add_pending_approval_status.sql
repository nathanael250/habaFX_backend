-- ============================================
-- Migration: Add PENDING_APPROVAL to cash_drawers.status ENUM
-- Date: 2026-01-27
-- Description: Adds PENDING_APPROVAL status to cash_drawers.status ENUM
-- Issue: Database ENUM only has 'open' and 'closed', but Java enum includes PENDING_APPROVAL
-- ============================================
-- This migration fixes the "Data truncated for column 'status'" error when submitting drawer closing
-- ============================================

-- Check current ENUM values (for reference)
-- SELECT COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_SCHEMA = DATABASE() 
-- AND TABLE_NAME = 'cash_drawers' 
-- AND COLUMN_NAME = 'status';

-- ============================================
-- Add PENDING_APPROVAL to existing ENUM
-- ============================================
-- The Java enum PENDING_APPROVAL is converted to 'pending_approval' (lowercase) by DrawerStatusConverter
-- This adds the new value to the ENUM
ALTER TABLE `cash_drawers` 
MODIFY COLUMN `status` ENUM('open','closed','pending_approval') NOT NULL DEFAULT 'closed';

-- ============================================
-- Alternative: If the above fails, try recreating ENUM with correct order
-- ============================================
-- Some MySQL versions may require recreating the ENUM. Uncomment if needed:
/*
-- Step 1: Ensure all existing data uses valid values
UPDATE `cash_drawers` SET `status` = 'closed' WHERE `status` NOT IN ('open', 'closed');

-- Step 2: Modify ENUM to include PENDING_APPROVAL (order doesn't matter functionally)
ALTER TABLE `cash_drawers` 
MODIFY COLUMN `status` ENUM('open','pending_approval','closed') NOT NULL DEFAULT 'closed';
*/

-- ============================================
-- VERIFICATION
-- ============================================
-- After running this migration, verify the ENUM was updated:
-- SELECT COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS 
-- WHERE TABLE_SCHEMA = DATABASE() 
-- AND TABLE_NAME = 'cash_drawers' 
-- AND COLUMN_NAME = 'status';
-- 
-- Expected result: enum('open','closed','pending_approval') or enum('open','pending_approval','closed')

-- ============================================
-- NOTES
-- ============================================
-- 1. The Java enum uses uppercase: PENDING_APPROVAL
-- 2. The database ENUM uses lowercase: pending_approval (matches 'open' and 'closed' pattern)
-- 3. The DrawerStatusConverter converts PENDING_APPROVAL -> 'pending_approval' automatically
-- 4. The order in the ENUM doesn't matter for functionality
-- 5. This fixes the error: "Data truncated for column 'status' at row 1"
-- 6. After running this migration, drawer closing submission should work correctly
