-- Migration: Add business_date column to cash_drawers table
-- Date: 2026-01-26
-- Description: Adds business_date column to track which business day a drawer belongs to

-- Add business_date column
ALTER TABLE `cash_drawers`
ADD COLUMN `business_date` DATE NULL AFTER `closed_at`;

-- Update existing records: set business_date to the date of opened_at (if available)
-- This ensures existing data has a business_date
UPDATE `cash_drawers`
SET `business_date` = DATE(`opened_at`)
WHERE `opened_at` IS NOT NULL;

-- For drawers without opened_at, set business_date to created_at date
UPDATE `cash_drawers`
SET `business_date` = DATE(`created_at`)
WHERE `business_date` IS NULL AND `created_at` IS NOT NULL;

-- Make the column NOT NULL after populating existing data
-- Note: This assumes all existing records have either opened_at or created_at
ALTER TABLE `cash_drawers`
MODIFY COLUMN `business_date` DATE NOT NULL;

-- Add index for better query performance when filtering by business date
CREATE INDEX `idx_cash_drawers_business_date` ON `cash_drawers` (`business_date`);

