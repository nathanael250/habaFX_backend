-- Delete bank_transactions rows with invalid entry_id references
DELETE bt
FROM bank_transactions bt
LEFT JOIN journal_entries je ON je.id = bt.entry_id
WHERE bt.entry_id IS NOT NULL
  AND je.id IS NULL;
