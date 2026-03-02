-- Enforce journal-line integrity and add reporting indexes.
-- Run this after `migration_add_base_amounts_to_journal_lines.sql`.

SET @base_currency_id := (SELECT id FROM currencies WHERE is_local = 1 LIMIT 1);

UPDATE journal_lines
SET currency_id = @base_currency_id
WHERE currency_id IS NULL;

UPDATE journal_lines
SET base_currency_id = @base_currency_id
WHERE base_currency_id IS NULL;

ALTER TABLE journal_lines
    MODIFY COLUMN currency_id INT NOT NULL,
    MODIFY COLUMN base_currency_id INT NOT NULL;

ALTER TABLE journal_lines
    ADD CONSTRAINT chk_journal_lines_one_side
        CHECK (NOT (debit > 0 AND credit > 0)),
    ADD CONSTRAINT chk_journal_lines_not_both_zero
        CHECK (NOT (debit = 0 AND credit = 0)),
    ADD CONSTRAINT chk_journal_lines_base_non_negative
        CHECK (base_debit >= 0 AND base_credit >= 0);

CREATE INDEX idx_journal_lines_entry_id ON journal_lines (journal_entry_id);
CREATE INDEX idx_journal_lines_account_id ON journal_lines (account_id);
CREATE INDEX idx_journal_lines_currency_id ON journal_lines (currency_id);
CREATE INDEX idx_journal_entries_date_period_status ON journal_entries (entry_date, period, status);
