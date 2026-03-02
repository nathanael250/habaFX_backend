-- =====================================================
-- Migration Script: Multi-Currency Drawer Support
-- =====================================================
-- This script migrates from single-currency drawers to multi-currency drawers
-- 
-- IMPORTANT: Backup your database before running this script!
-- =====================================================

-- Step 1: Create the new cash_drawer_currencies table
-- =====================================================
CREATE TABLE IF NOT EXISTS `cash_drawer_currencies` (
  `id` int NOT NULL AUTO_INCREMENT,
  `drawer_id` int NOT NULL,
  `currency_id` int NOT NULL,
  `opening_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `current_balance` decimal(24,6) NOT NULL DEFAULT '0.000000',
  `closing_balance` decimal(24,6) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_drawer_currency` (`drawer_id`, `currency_id`),
  KEY `fk_drawer_currency_drawer` (`drawer_id`),
  KEY `fk_drawer_currency_currency` (`currency_id`),
  CONSTRAINT `fk_drawer_currency_drawer` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_drawer_currency_currency` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Step 2: Migrate existing data from cash_drawers to cash_drawer_currencies
-- =====================================================
-- This preserves existing drawer data by creating currency entries
INSERT INTO `cash_drawer_currencies` (`drawer_id`, `currency_id`, `opening_balance`, `current_balance`, `closing_balance`, `created_at`, `updated_at`)
SELECT 
    `id` as `drawer_id`,
    `currency_id`,
    `opening_balance`,
    `opening_balance` as `current_balance`, -- Initialize current balance with opening
    `closing_balance`,
    `created_at`,
    `updated_at`
FROM `cash_drawers`
WHERE `opening_balance` IS NOT NULL
  AND `currency_id` IS NOT NULL;

-- Step 3: Update current_balance based on cash_movements
-- =====================================================
-- This calculates the actual current balance from movements
-- Note: This is a simplified calculation. You may need to adjust based on your movement types.

UPDATE `cash_drawer_currencies` cdc
INNER JOIN `cash_drawers` cd ON cdc.drawer_id = cd.id
SET cdc.current_balance = (
    SELECT 
        cdc.opening_balance + 
        COALESCE(SUM(
            CASE 
                WHEN cm.movement_type IN ('transaction', 'float_in', 'transfer_in', 'ar') THEN cm.amount
                WHEN cm.movement_type IN ('float_out', 'expense', 'transfer_out', 'ap') THEN -cm.amount
                WHEN cm.movement_type = 'adjustment' THEN cm.amount
                ELSE 0
            END
        ), 0)
    FROM `cash_movements` cm
    WHERE cm.drawer_id = cd.id
)
WHERE cd.status = 'open';

-- Step 4: Remove currency-specific columns from cash_drawers
-- =====================================================
-- WARNING: Only run this after verifying the migration worked correctly!
-- Uncomment the lines below after testing:

-- ALTER TABLE `cash_drawers`
--   DROP FOREIGN KEY IF EXISTS `cash_drawers_ibfk_2`,  -- Drop foreign key to currencies
--   DROP COLUMN `currency_id`,
--   DROP COLUMN `opening_balance`,
--   DROP COLUMN `closing_balance`;

-- Step 5: Update unique constraint on cash_drawers
-- =====================================================
-- Remove the old unique constraint that included currency_id
-- Add new constraint for user + status + opened_at

-- ALTER TABLE `cash_drawers`
--   DROP INDEX IF EXISTS `uq_user_currency_status_opened`,
--   ADD UNIQUE KEY `uq_user_status_opened` (`user_id`, `status`, `opened_at`);

-- =====================================================
-- Verification Queries (run these to verify migration)
-- =====================================================

-- Check that all drawers have currency entries
-- SELECT cd.id, cd.user_id, COUNT(cdc.id) as currency_count
-- FROM cash_drawers cd
-- LEFT JOIN cash_drawer_currencies cdc ON cd.id = cdc.drawer_id
-- GROUP BY cd.id, cd.user_id;

-- Check current balances match expected values
-- SELECT cdc.id, cdc.drawer_id, cdc.currency_id, cdc.opening_balance, cdc.current_balance
-- FROM cash_drawer_currencies cdc
-- ORDER BY cdc.drawer_id, cdc.currency_id;

-- =====================================================
-- Rollback Script (if needed)
-- =====================================================
-- If you need to rollback, you can restore the old structure:
-- 
-- 1. Restore columns to cash_drawers (if dropped):
--    ALTER TABLE `cash_drawers`
--      ADD COLUMN `currency_id` int NOT NULL AFTER `user_id`,
--      ADD COLUMN `opening_balance` decimal(24,6) NOT NULL DEFAULT '0.000000' AFTER `status`,
--      ADD COLUMN `closing_balance` decimal(24,6) DEFAULT NULL AFTER `opening_balance`,
--      ADD CONSTRAINT `cash_drawers_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`);
--
-- 2. Migrate data back (if needed):
--    UPDATE `cash_drawers` cd
--    INNER JOIN `cash_drawer_currencies` cdc ON cd.id = cdc.drawer_id
--    SET cd.currency_id = cdc.currency_id,
--        cd.opening_balance = cdc.opening_balance,
--        cd.closing_balance = cdc.closing_balance
--    WHERE cdc.id = (
--        SELECT MIN(id) FROM cash_drawer_currencies WHERE drawer_id = cd.id
--    );
--
-- 3. Drop the new table:
--    DROP TABLE IF EXISTS `cash_drawer_currencies`;

