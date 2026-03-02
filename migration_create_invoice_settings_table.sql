-- Create table for invoice/receipt print settings
-- One active row is expected (default id = 1)

CREATE TABLE IF NOT EXISTS invoice_settings (
  id INT NOT NULL AUTO_INCREMENT,
  company_name VARCHAR(150) NOT NULL,
  company_address VARCHAR(255) DEFAULT NULL,
  company_phone VARCHAR(50) DEFAULT NULL,
  company_email VARCHAR(150) DEFAULT NULL,
  company_tin VARCHAR(50) DEFAULT NULL,
  logo_url VARCHAR(500) DEFAULT NULL,
  header_text VARCHAR(255) DEFAULT NULL,
  footer_text VARCHAR(500) DEFAULT NULL,
  show_logo TINYINT(1) NOT NULL DEFAULT 1,
  show_tin TINYINT(1) NOT NULL DEFAULT 1,
  show_cashier TINYINT(1) NOT NULL DEFAULT 1,
  show_exchange_rate TINYINT(1) NOT NULL DEFAULT 1,
  show_transaction_reference TINYINT(1) NOT NULL DEFAULT 1,
  paper_size ENUM('A4','A5','RECEIPT_80MM','RECEIPT_58MM') NOT NULL DEFAULT 'RECEIPT_80MM',
  print_copies INT NOT NULL DEFAULT 1,
  invoice_prefix VARCHAR(20) NOT NULL DEFAULT 'INV',
  next_invoice_number BIGINT NOT NULL DEFAULT 1,
  reset_number_daily TINYINT(1) NOT NULL DEFAULT 0,
  is_active TINYINT(1) NOT NULL DEFAULT 1,
  updated_by INT DEFAULT NULL,
  created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_invoice_settings_active (is_active),
  KEY idx_invoice_settings_updated_by (updated_by),
  CONSTRAINT invoice_settings_ibfk_updated_by
    FOREIGN KEY (updated_by) REFERENCES users (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- Seed default settings row (safe to run multiple times)
INSERT INTO invoice_settings (
  id, company_name, paper_size, print_copies, invoice_prefix, next_invoice_number, is_active
)
SELECT
  1, 'HabaFX Forex Bureau', 'RECEIPT_80MM', 1, 'INV', 1, 1
WHERE NOT EXISTS (
  SELECT 1 FROM invoice_settings WHERE id = 1
);
