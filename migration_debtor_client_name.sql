-- Migration Script: Change debtors table from client_id to client_name
-- This migration removes the foreign key relationship with clients table
-- and stores the client name directly as text

USE haba_fx_bm;

-- Step 1: Add the new client_name column
ALTER TABLE `debtors` 
ADD COLUMN `client_name` VARCHAR(150) NULL AFTER `id`;

-- Step 2: Migrate existing data from clients table to client_name
UPDATE `debtors` d
INNER JOIN `clients` c ON d.client_id = c.id
SET d.client_name = c.full_name;

-- Step 3: Make client_name NOT NULL after data migration
ALTER TABLE `debtors` 
MODIFY COLUMN `client_name` VARCHAR(150) NOT NULL;

-- Step 4: Drop the foreign key constraint
-- Note: The constraint name may vary. Check with: SHOW CREATE TABLE debtors;
-- Common names: debtors_ibfk_1, fk_debtors_client, etc.
-- If the constraint name is different, update it below:
ALTER TABLE `debtors` 
DROP FOREIGN KEY `debtors_ibfk_1`;

-- If the above fails, find the constraint name first:
-- SELECT CONSTRAINT_NAME 
-- FROM information_schema.KEY_COLUMN_USAGE 
-- WHERE TABLE_SCHEMA = 'haba_fx_bm' 
--   AND TABLE_NAME = 'debtors' 
--   AND COLUMN_NAME = 'client_id' 
--   AND REFERENCED_TABLE_NAME IS NOT NULL;

-- Step 5: Drop the index on client_id
ALTER TABLE `debtors` 
DROP INDEX `idx_client_id`;

-- Step 6: Drop the client_id column
ALTER TABLE `debtors` 
DROP COLUMN `client_id`;

-- Verification query (run this to verify the migration)
-- SELECT id, client_name, amount, currency_id, status FROM debtors LIMIT 10;
