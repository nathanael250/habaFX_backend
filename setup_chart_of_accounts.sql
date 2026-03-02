-- Chart of Accounts Setup Script
-- Run this after creating currencies to set up basic accounts for transactions
-- IMPORTANT: Update the currency_id values to match your actual currency IDs

USE haba_fx_bm;

-- First, check what currencies you have
-- SELECT id, code, name FROM currencies;

-- Create Local Currency Cash Account (TZS - adjust currency_id as needed)
-- Replace currency_id=2 with your local currency ID
INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
VALUES ('CASH-LOCAL', 'Cash - Local Currency', 'asset', 2, 1, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Create USD Cash Account (adjust currency_id as needed)
-- Replace currency_id=1 with your USD currency ID
INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
VALUES ('CASH-USD', 'Cash - USD', 'asset', 1, 1, 1, NOW(), NOW())
ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Create EUR Cash Account (if you trade EUR - adjust currency_id as needed)
-- Uncomment and adjust currency_id if you trade EUR
-- INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
-- VALUES ('CASH-EUR', 'Cash - EUR', 'asset', 3, 1, 1, NOW(), NOW())
-- ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Create GBP Cash Account (if you trade GBP - adjust currency_id as needed)
-- Uncomment and adjust currency_id if you trade GBP
-- INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
-- VALUES ('CASH-GBP', 'Cash - GBP', 'asset', 4, 1, 1, NOW(), NOW())
-- ON DUPLICATE KEY UPDATE name = VALUES(name);

-- Verify accounts were created
SELECT id, code, name, category, currency_id, is_active, is_postable 
FROM accounts 
WHERE category = 'asset' 
ORDER BY code;

