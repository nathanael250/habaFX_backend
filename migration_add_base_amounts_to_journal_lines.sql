-- Add base currency columns to journal_lines and backfill using BUY rate

ALTER TABLE journal_lines
  ADD COLUMN base_currency_id INT NULL AFTER currency_id,
  ADD COLUMN fx_rate_used DECIMAL(24,10) NULL AFTER base_currency_id,
  ADD COLUMN base_debit DECIMAL(24,6) NOT NULL DEFAULT 0 AFTER fx_rate_used,
  ADD COLUMN base_credit DECIMAL(24,6) NOT NULL DEFAULT 0 AFTER base_debit,
  ADD KEY idx_base_currency_id (base_currency_id),
  ADD CONSTRAINT journal_lines_ibfk_base_currency FOREIGN KEY (base_currency_id) REFERENCES currencies(id);

-- Set base currency and decimals (assumes one local currency)
SET @base_currency_id := (SELECT id FROM currencies WHERE is_local = 1 LIMIT 1);
SET @base_decimals := COALESCE((SELECT decimals FROM currencies WHERE id = @base_currency_id), 2);

-- Local currency or missing currency: base = debit/credit (rate = 1)
UPDATE journal_lines jl
JOIN journal_entries je ON je.id = jl.journal_entry_id
SET jl.base_currency_id = @base_currency_id,
    jl.fx_rate_used = 1,
    jl.base_debit = ROUND(jl.debit, @base_decimals),
    jl.base_credit = ROUND(jl.credit, @base_decimals)
WHERE jl.currency_id = @base_currency_id OR jl.currency_id IS NULL;

-- Foreign currency: convert using BUY rate valid on entry_date
UPDATE journal_lines jl
JOIN journal_entries je ON je.id = jl.journal_entry_id
SET jl.base_currency_id = @base_currency_id,
    jl.fx_rate_used = (
        SELECT er.buy_rate
        FROM exchange_rates er
        WHERE er.currency_id = jl.currency_id
          AND er.effective_from <= CONCAT(je.entry_date, ' 23:59:59')
          AND (er.effective_to IS NULL OR er.effective_to >= CONCAT(je.entry_date, ' 00:00:00'))
          AND er.is_active = 1
        ORDER BY er.effective_from DESC
        LIMIT 1
    ),
    jl.base_debit = ROUND(jl.debit * (
        SELECT er.buy_rate
        FROM exchange_rates er
        WHERE er.currency_id = jl.currency_id
          AND er.effective_from <= CONCAT(je.entry_date, ' 23:59:59')
          AND (er.effective_to IS NULL OR er.effective_to >= CONCAT(je.entry_date, ' 00:00:00'))
          AND er.is_active = 1
        ORDER BY er.effective_from DESC
        LIMIT 1
    ), @base_decimals),
    jl.base_credit = ROUND(jl.credit * (
        SELECT er.buy_rate
        FROM exchange_rates er
        WHERE er.currency_id = jl.currency_id
          AND er.effective_from <= CONCAT(je.entry_date, ' 23:59:59')
          AND (er.effective_to IS NULL OR er.effective_to >= CONCAT(je.entry_date, ' 00:00:00'))
          AND er.is_active = 1
        ORDER BY er.effective_from DESC
        LIMIT 1
    ), @base_decimals)
WHERE jl.currency_id IS NOT NULL
  AND jl.currency_id <> @base_currency_id
  AND EXISTS (
      SELECT 1
      FROM exchange_rates er
      WHERE er.currency_id = jl.currency_id
        AND er.effective_from <= CONCAT(je.entry_date, ' 23:59:59')
        AND (er.effective_to IS NULL OR er.effective_to >= CONCAT(je.entry_date, ' 00:00:00'))
        AND er.is_active = 1
  );
