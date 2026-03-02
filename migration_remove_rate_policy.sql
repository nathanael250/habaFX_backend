-- Remove Rate Policy tables/columns from HabaFX (manual rates only)
-- Safe for MySQL 8+ (uses INFORMATION_SCHEMA to drop if present)

-- 1) Drop FK from exchange_rates.policy_id -> rate_policies.id (if it exists)
SET @fk := (
    SELECT CONSTRAINT_NAME
    FROM information_schema.KEY_COLUMN_USAGE
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'exchange_rates'
      AND COLUMN_NAME = 'policy_id'
      AND REFERENCED_TABLE_NAME = 'rate_policies'
    LIMIT 1
);
SET @sql := IF(@fk IS NULL, 'SELECT 1', CONCAT('ALTER TABLE exchange_rates DROP FOREIGN KEY ', @fk));
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 2) Drop index on policy_id (if it exists)
SET @idx := (
    SELECT INDEX_NAME
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'exchange_rates'
      AND COLUMN_NAME = 'policy_id'
    LIMIT 1
);
SET @sql := IF(@idx IS NULL, 'SELECT 1', CONCAT('DROP INDEX ', @idx, ' ON exchange_rates'));
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 3) Drop policy_id column (if it exists)
SET @col := (
    SELECT COLUMN_NAME
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'exchange_rates'
      AND COLUMN_NAME = 'policy_id'
    LIMIT 1
);
SET @sql := IF(@col IS NULL, 'SELECT 1', 'ALTER TABLE exchange_rates DROP COLUMN policy_id');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 4) Drop rate_policies table (if it exists)
DROP TABLE IF EXISTS rate_policies;

-- 5) Add recommended index for active lookups (currency_id + is_active)
-- If it already exists, this will error; adjust name if needed.
ALTER TABLE exchange_rates
  ADD INDEX idx_exchange_rates_currency_active (currency_id, is_active);
