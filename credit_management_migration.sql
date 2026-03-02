-- Credit Management Migration Script
-- Adds credit fields to clients table and payment tracking to fx_transactions table

-- Add credit fields to clients table
ALTER TABLE clients 
ADD COLUMN IF NOT EXISTS credit_allowed BOOLEAN NOT NULL DEFAULT FALSE,
ADD COLUMN IF NOT EXISTS credit_limit DECIMAL(24, 6) NULL,
ADD COLUMN IF NOT EXISTS payment_terms_days INT NULL;

-- Add payment tracking fields to fx_transactions table
ALTER TABLE fx_transactions
ADD COLUMN IF NOT EXISTS paid_amount DECIMAL(24, 6) NULL,
ADD COLUMN IF NOT EXISTS balance_amount DECIMAL(24, 6) NULL,
ADD COLUMN IF NOT EXISTS due_date DATE NULL;

-- Update existing transactions to have full payment (backward compatibility)
UPDATE fx_transactions 
SET paid_amount = local_amount,
    balance_amount = 0
WHERE paid_amount IS NULL;

-- Add index for credit queries
CREATE INDEX IF NOT EXISTS idx_clients_credit_allowed ON clients(credit_allowed);
CREATE INDEX IF NOT EXISTS idx_fx_transactions_due_date ON fx_transactions(due_date);
CREATE INDEX IF NOT EXISTS idx_fx_transactions_balance ON fx_transactions(balance_amount);

-- Add comments for documentation
ALTER TABLE clients MODIFY COLUMN credit_allowed BOOLEAN NOT NULL DEFAULT FALSE 
    COMMENT 'Whether this client is allowed to make credit purchases';
ALTER TABLE clients MODIFY COLUMN credit_limit DECIMAL(24, 6) NULL 
    COMMENT 'Maximum outstanding balance allowed for this client';
ALTER TABLE clients MODIFY COLUMN payment_terms_days INT NULL 
    COMMENT 'Default payment terms in days for credit transactions';

ALTER TABLE fx_transactions MODIFY COLUMN paid_amount DECIMAL(24, 6) NULL 
    COMMENT 'Amount actually paid by client';
ALTER TABLE fx_transactions MODIFY COLUMN balance_amount DECIMAL(24, 6) NULL 
    COMMENT 'Outstanding balance (local_amount - paid_amount)';
ALTER TABLE fx_transactions MODIFY COLUMN due_date DATE NULL 
    COMMENT 'Due date for payment of outstanding balance';

