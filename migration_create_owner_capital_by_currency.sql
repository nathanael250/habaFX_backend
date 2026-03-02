-- Create Owner's Capital accounts per currency (children of Owner's Capital)
-- Assumes:
--  - Parent Owner's Capital has code = '3000'
--  - Currencies exist with codes: RWF, USD, EUR, GBP, KES, CAD

INSERT INTO accounts (code, name, category, parent_id, currency_id, is_postable, is_active)
SELECT '3001', 'Owner''s Capital - RWF', 'equity', p.id, c.id, 1, 1
FROM accounts p
JOIN currencies c ON c.code = 'RWF'
WHERE p.code = '3000'
  AND NOT EXISTS (
    SELECT 1 FROM accounts a WHERE a.code = '3001'
  );

INSERT INTO accounts (code, name, category, parent_id, currency_id, is_postable, is_active)
SELECT '3002', 'Owner''s Capital - USD', 'equity', p.id, c.id, 1, 1
FROM accounts p
JOIN currencies c ON c.code = 'USD'
WHERE p.code = '3000'
  AND NOT EXISTS (
    SELECT 1 FROM accounts a WHERE a.code = '3002'
  );

INSERT INTO accounts (code, name, category, parent_id, currency_id, is_postable, is_active)
SELECT '3003', 'Owner''s Capital - EUR', 'equity', p.id, c.id, 1, 1
FROM accounts p
JOIN currencies c ON c.code = 'EUR'
WHERE p.code = '3000'
  AND NOT EXISTS (
    SELECT 1 FROM accounts a WHERE a.code = '3003'
  );

INSERT INTO accounts (code, name, category, parent_id, currency_id, is_postable, is_active)
SELECT '3004', 'Owner''s Capital - GBP', 'equity', p.id, c.id, 1, 1
FROM accounts p
JOIN currencies c ON c.code = 'GBP'
WHERE p.code = '3000'
  AND NOT EXISTS (
    SELECT 1 FROM accounts a WHERE a.code = '3004'
  );

INSERT INTO accounts (code, name, category, parent_id, currency_id, is_postable, is_active)
SELECT '3005', 'Owner''s Capital - KES', 'equity', p.id, c.id, 1, 1
FROM accounts p
JOIN currencies c ON c.code = 'KES'
WHERE p.code = '3000'
  AND NOT EXISTS (
    SELECT 1 FROM accounts a WHERE a.code = '3005'
  );

INSERT INTO accounts (code, name, category, parent_id, currency_id, is_postable, is_active)
SELECT '3006', 'Owner''s Capital - CAD', 'equity', p.id, c.id, 1, 1
FROM accounts p
JOIN currencies c ON c.code = 'CAD'
WHERE p.code = '3000'
  AND NOT EXISTS (
    SELECT 1 FROM accounts a WHERE a.code = '3006'
  );
