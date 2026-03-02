-- Truncate all tables EXCEPT the keep list provided by user.
-- Keep list:
-- accounting_periods, accounts, bank_accounts, cash_drawer_currencies, cash_drawers,
-- exchange_rates, expense_categories, expenses, journal_entries, journal_lines,
-- menu_items, permissions, role_permissions, roles, user_roles, users

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE bank_transactions;
TRUNCATE TABLE cash_movements;
TRUNCATE TABLE clients;
TRUNCATE TABLE creditors;
TRUNCATE TABLE currencies;
TRUNCATE TABLE day_close;
TRUNCATE TABLE day_close_drawers;
TRUNCATE TABLE day_currency_inventory;
TRUNCATE TABLE fx_transactions;
SET FOREIGN_KEY_CHECKS = 1;
