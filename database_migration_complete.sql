-- ========================================
-- HABA FX BUREAU MANAGEMENT SYSTEM
-- Database Migration Script
-- All New Tables and Schema Changes
-- ========================================

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

-- ========================================
-- 1. JOURNALS TABLE
-- ========================================
-- Purpose: Categorize journal entries by type (Forex Journal, General Journal, etc.)

DROP TABLE IF EXISTS `journals`;

CREATE TABLE `journals` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `code` VARCHAR(20) NOT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  `is_active` TINYINT(1) NOT NULL DEFAULT '1',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_journal_code` (`code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Add journal_id to journal_entries (only if column doesn't exist)
SET @col_exists = 0;
SELECT COUNT(*) INTO @col_exists 
FROM INFORMATION_SCHEMA.COLUMNS 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'journal_entries' 
  AND COLUMN_NAME = 'journal_id';

SET @sql = IF(@col_exists = 0,
  'ALTER TABLE `journal_entries` ADD COLUMN `journal_id` INT DEFAULT NULL AFTER `id`',
  'SELECT "Column journal_id already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add foreign key constraint (only if it doesn't exist)
SET @fk_exists = 0;
SELECT COUNT(*) INTO @fk_exists 
FROM INFORMATION_SCHEMA.KEY_COLUMN_USAGE 
WHERE TABLE_SCHEMA = DATABASE() 
  AND TABLE_NAME = 'journal_entries' 
  AND CONSTRAINT_NAME = 'journal_entries_ibfk_journal';

SET @sql = IF(@fk_exists = 0,
  'ALTER TABLE `journal_entries` ADD KEY `journal_id` (`journal_id`), ADD CONSTRAINT `journal_entries_ibfk_journal` FOREIGN KEY (`journal_id`) REFERENCES `journals` (`id`) ON DELETE RESTRICT',
  'SELECT "Foreign key already exists" AS message');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Insert default journals (only if they don't exist)
INSERT INTO `journals` (`name`, `code`, `description`) 
SELECT * FROM (
  SELECT 'Forex Transaction Journal' AS name, 'FXJ' AS code, 'Automatic entries from currency buy/sell transactions' AS description
  UNION ALL SELECT 'General Journal', 'GJ', 'Manual journal entries and adjustments'
  UNION ALL SELECT 'Cash Receipts Journal', 'CRJ', 'Cash received transactions'
  UNION ALL SELECT 'Cash Disbursements Journal', 'CDJ', 'Cash paid transactions'
  UNION ALL SELECT 'Expense Journal', 'EJ', 'Expense transactions'
  UNION ALL SELECT 'Accounts Receivable Journal', 'ARJ', 'Debtor transactions'
  UNION ALL SELECT 'Accounts Payable Journal', 'APJ', 'Creditor transactions'
  UNION ALL SELECT 'Bank Journal', 'BJ', 'Bank account transactions'
) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM `journals` WHERE `code` = tmp.code);

-- Update existing journal_entries to use appropriate journals
UPDATE `journal_entries` je
SET je.`journal_id` = (
  CASE 
    WHEN je.`source_type` = 'FX_TRANSACTION' THEN (SELECT id FROM journals WHERE code = 'FXJ' LIMIT 1)
    WHEN je.`source_type` = 'MANUAL' THEN (SELECT id FROM journals WHERE code = 'GJ' LIMIT 1)
    ELSE (SELECT id FROM journals WHERE code = 'GJ' LIMIT 1)
  END
)
WHERE je.`journal_id` IS NULL;

-- ========================================
-- 2. EXPENSE MANAGEMENT
-- ========================================

-- Expense Categories
DROP TABLE IF EXISTS `expense_categories`;

CREATE TABLE `expense_categories` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `description` VARCHAR(255) DEFAULT NULL,
  `account_id` INT NOT NULL,
  `is_active` TINYINT(1) NOT NULL DEFAULT '1',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_account_id` (`account_id`),
  CONSTRAINT `expense_categories_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Expenses
DROP TABLE IF EXISTS `expenses`;

CREATE TABLE `expenses` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `category_id` INT NOT NULL,
  `amount` DECIMAL(24,6) NOT NULL,
  `currency_id` INT NOT NULL,
  `description` TEXT,
  `expense_date` DATE NOT NULL,
  `payment_method` ENUM('cash','bank','other') NOT NULL DEFAULT 'cash',
  `drawer_id` INT DEFAULT NULL,
  `bank_account_id` INT DEFAULT NULL,
  `entry_id` INT DEFAULT NULL,
  `created_by` INT NOT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_currency_id` (`currency_id`),
  KEY `idx_drawer_id` (`drawer_id`),
  KEY `idx_bank_account_id` (`bank_account_id`),
  KEY `idx_entry_id` (`entry_id`),
  KEY `idx_created_by` (`created_by`),
  CONSTRAINT `expenses_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `expense_categories` (`id`),
  CONSTRAINT `expenses_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  CONSTRAINT `expenses_ibfk_3` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`),
  CONSTRAINT `expenses_ibfk_4` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  CONSTRAINT `expenses_ibfk_5` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ========================================
-- 3. DEBTORS (ACCOUNTS RECEIVABLE)
-- ========================================

DROP TABLE IF EXISTS `debtors`;

CREATE TABLE `debtors` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `client_id` INT NOT NULL,
  `amount` DECIMAL(24,6) NOT NULL,
  `currency_id` INT NOT NULL,
  `reason` VARCHAR(255),
  `description` TEXT,
  `status` ENUM('unpaid','paid','partial') NOT NULL DEFAULT 'unpaid',
  `entry_id` INT DEFAULT NULL,
  `payment_entry_id` INT DEFAULT NULL,
  `due_date` DATE DEFAULT NULL,
  `paid_amount` DECIMAL(24,6) DEFAULT 0,
  `created_by` INT NOT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_client_id` (`client_id`),
  KEY `idx_currency_id` (`currency_id`),
  KEY `idx_entry_id` (`entry_id`),
  KEY `idx_payment_entry_id` (`payment_entry_id`),
  KEY `idx_created_by` (`created_by`),
  CONSTRAINT `debtors_ibfk_1` FOREIGN KEY (`client_id`) REFERENCES `clients` (`id`),
  CONSTRAINT `debtors_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  CONSTRAINT `debtors_ibfk_3` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  CONSTRAINT `debtors_ibfk_4` FOREIGN KEY (`payment_entry_id`) REFERENCES `journal_entries` (`id`),
  CONSTRAINT `debtors_ibfk_5` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ========================================
-- 4. CREDITORS (ACCOUNTS PAYABLE)
-- ========================================

DROP TABLE IF EXISTS `creditors`;

CREATE TABLE `creditors` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(150) NOT NULL,
  `contact_info` VARCHAR(255),
  `amount` DECIMAL(24,6) NOT NULL,
  `currency_id` INT NOT NULL,
  `reason` VARCHAR(255),
  `description` TEXT,
  `status` ENUM('unpaid','paid','partial') NOT NULL DEFAULT 'unpaid',
  `entry_id` INT DEFAULT NULL,
  `payment_entry_id` INT DEFAULT NULL,
  `due_date` DATE DEFAULT NULL,
  `paid_amount` DECIMAL(24,6) DEFAULT 0,
  `created_by` INT NOT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_currency_id` (`currency_id`),
  KEY `idx_entry_id` (`entry_id`),
  KEY `idx_payment_entry_id` (`payment_entry_id`),
  KEY `idx_created_by` (`created_by`),
  CONSTRAINT `creditors_ibfk_1` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  CONSTRAINT `creditors_ibfk_2` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  CONSTRAINT `creditors_ibfk_3` FOREIGN KEY (`payment_entry_id`) REFERENCES `journal_entries` (`id`),
  CONSTRAINT `creditors_ibfk_4` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ========================================
-- 5. BANK ACCOUNT MANAGEMENT
-- ========================================

-- Bank Accounts
DROP TABLE IF EXISTS `bank_accounts`;

CREATE TABLE `bank_accounts` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `account_id` INT NOT NULL,
  `bank_name` VARCHAR(100) NOT NULL,
  `branch` VARCHAR(100),
  `account_number` VARCHAR(50) NOT NULL,
  `account_type` ENUM('checking','savings','current') NOT NULL DEFAULT 'checking',
  `currency_id` INT NOT NULL,
  `opening_balance` DECIMAL(24,6) NOT NULL DEFAULT 0,
  `current_balance` DECIMAL(24,6) NOT NULL DEFAULT 0,
  `status` ENUM('active','inactive','closed') NOT NULL DEFAULT 'active',
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_account_number` (`account_number`),
  KEY `idx_account_id` (`account_id`),
  KEY `idx_currency_id` (`currency_id`),
  CONSTRAINT `bank_accounts_ibfk_1` FOREIGN KEY (`account_id`) REFERENCES `accounts` (`id`),
  CONSTRAINT `bank_accounts_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Bank Transactions
DROP TABLE IF EXISTS `bank_transactions`;

CREATE TABLE `bank_transactions` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `bank_account_id` INT NOT NULL,
  `transaction_type` ENUM('deposit','withdrawal','transfer','fee','interest') NOT NULL,
  `amount` DECIMAL(24,6) NOT NULL,
  `currency_id` INT NOT NULL,
  `description` TEXT,
  `reference_number` VARCHAR(100),
  `transaction_date` DATE NOT NULL,
  `entry_id` INT DEFAULT NULL,
  `related_bank_account_id` INT DEFAULT NULL,
  `created_by` INT NOT NULL,
  `created_at` TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_bank_account_id` (`bank_account_id`),
  KEY `idx_currency_id` (`currency_id`),
  KEY `idx_entry_id` (`entry_id`),
  KEY `idx_related_bank_account_id` (`related_bank_account_id`),
  KEY `idx_created_by` (`created_by`),
  CONSTRAINT `bank_transactions_ibfk_1` FOREIGN KEY (`bank_account_id`) REFERENCES `bank_accounts` (`id`),
  CONSTRAINT `bank_transactions_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`),
  CONSTRAINT `bank_transactions_ibfk_3` FOREIGN KEY (`entry_id`) REFERENCES `journal_entries` (`id`),
  CONSTRAINT `bank_transactions_ibfk_4` FOREIGN KEY (`related_bank_account_id`) REFERENCES `bank_accounts` (`id`),
  CONSTRAINT `bank_transactions_ibfk_5` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ========================================
-- 6. DAY CLOSING MANAGEMENT
-- ========================================

-- Day Close (Daily Closing Header)
DROP TABLE IF EXISTS `day_close`;

CREATE TABLE `day_close` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `close_date` DATE NOT NULL,
  `closed_by` INT NOT NULL,
  `status` ENUM('open','closed','locked') NOT NULL DEFAULT 'open',
  `total_cash_expected` DECIMAL(24,6) NOT NULL DEFAULT 0.000000,
  `total_cash_actual` DECIMAL(24,6) NOT NULL DEFAULT 0.000000,
  `total_variance` DECIMAL(24,6) GENERATED ALWAYS AS (`total_cash_actual` - `total_cash_expected`) STORED,
  `total_transactions` INT DEFAULT 0,
  `total_buy_amount` DECIMAL(24,6) DEFAULT 0.000000,
  `total_sell_amount` DECIMAL(24,6) DEFAULT 0.000000,
  `total_profit` DECIMAL(24,6) DEFAULT 0.000000,
  `notes` TEXT NULL,
  `closed_at` TIMESTAMP NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_close_date` (`close_date`),
  KEY `idx_closed_by` (`closed_by`),
  KEY `idx_status` (`status`),
  CONSTRAINT `day_close_ibfk_1` FOREIGN KEY (`closed_by`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Day Currency Inventory (Daily Currency Snapshot)
DROP TABLE IF EXISTS `day_currency_inventory`;

CREATE TABLE `day_currency_inventory` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `day_close_id` INT NOT NULL,
  `currency_id` INT NOT NULL,
  `opening_balance` DECIMAL(24,6) NOT NULL DEFAULT 0.000000,
  `bought` DECIMAL(24,6) NOT NULL DEFAULT 0.000000,
  `sold` DECIMAL(24,6) NOT NULL DEFAULT 0.000000,
  `system_closing` DECIMAL(24,6) NOT NULL DEFAULT 0.000000,
  `actual_closing` DECIMAL(24,6) DEFAULT NULL,
  `variance` DECIMAL(24,6) GENERATED ALWAYS AS (
    COALESCE(`actual_closing`, 0) - `system_closing`
  ) STORED,
  `notes` VARCHAR(255) NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_day_currency` (`day_close_id`, `currency_id`),
  KEY `idx_currency_id` (`currency_id`),
  CONSTRAINT `day_currency_inventory_ibfk_1` FOREIGN KEY (`day_close_id`) REFERENCES `day_close` (`id`) ON DELETE CASCADE,
  CONSTRAINT `day_currency_inventory_ibfk_2` FOREIGN KEY (`currency_id`) REFERENCES `currencies` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Day Close Drawers (Link to Cash Drawers)
DROP TABLE IF EXISTS `day_close_drawers`;

CREATE TABLE `day_close_drawers` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `day_close_id` INT NOT NULL,
  `drawer_id` INT NOT NULL,
  `opening_balance` DECIMAL(24,6) NOT NULL,
  `system_balance` DECIMAL(24,6) NOT NULL,
  `physical_count` DECIMAL(24,6) DEFAULT NULL,
  `variance` DECIMAL(24,6) GENERATED ALWAYS AS (
    COALESCE(`physical_count`, `system_balance`) - `system_balance`
  ) STORED,
  `notes` VARCHAR(255) NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_day_drawer` (`day_close_id`, `drawer_id`),
  KEY `idx_drawer_id` (`drawer_id`),
  CONSTRAINT `day_close_drawers_ibfk_1` FOREIGN KEY (`day_close_id`) REFERENCES `day_close` (`id`) ON DELETE CASCADE,
  CONSTRAINT `day_close_drawers_ibfk_2` FOREIGN KEY (`drawer_id`) REFERENCES `cash_drawers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- ========================================
-- SUMMARY OF CHANGES
-- ========================================
-- 
-- NEW TABLES ADDED:
-- 1. journals (8 default journals inserted)
-- 2. expense_categories
-- 3. expenses
-- 4. debtors
-- 5. creditors
-- 6. bank_accounts
-- 7. bank_transactions
-- 8. day_close
-- 9. day_currency_inventory
-- 10. day_close_drawers
--
-- MODIFIED TABLES:
-- 1. journal_entries (added journal_id column)
--
-- TOTAL: 10 new tables, 1 modified table
--
-- ========================================

COMMIT;

