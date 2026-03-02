-- Migration: Add account_id column to debtors and creditors tables
-- Date: 2026-01-27
-- Description: Adds account_id foreign key to link debtors/creditors with Chart of Accounts

-- Add account_id to debtors table
ALTER TABLE debtors 
ADD COLUMN account_id INT NULL AFTER currency_id;

-- Add account_id to creditors table
ALTER TABLE creditors 
ADD COLUMN account_id INT NULL AFTER currency_id;

-- Add foreign key constraints
ALTER TABLE debtors 
ADD CONSTRAINT fk_debtor_account 
FOREIGN KEY (account_id) REFERENCES accounts(id) 
ON DELETE RESTRICT ON UPDATE CASCADE;

ALTER TABLE creditors 
ADD CONSTRAINT fk_creditor_account 
FOREIGN KEY (account_id) REFERENCES accounts(id) 
ON DELETE RESTRICT ON UPDATE CASCADE;

-- Add indexes for better query performance
CREATE INDEX idx_debtor_account_id ON debtors(account_id);
CREATE INDEX idx_creditor_account_id ON creditors(account_id);

-- Note: After migration, update existing records manually or set account_id to NOT NULL
-- For existing records, you may want to:
-- 1. Set a default account for debtors (e.g., a default revenue account)
-- 2. Set a default account for creditors (e.g., a default expense account)
-- 3. Then make account_id NOT NULL:
--    ALTER TABLE debtors MODIFY COLUMN account_id INT NOT NULL;
--    ALTER TABLE creditors MODIFY COLUMN account_id INT NOT NULL;
