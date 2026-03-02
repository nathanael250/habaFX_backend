-- ============================================
-- Migration: Add Missing Menu Permissions
-- Date: 2026-01-27
-- Description: Adds missing permissions for Operations, My Drawer (Cashier), Finance, Reports, and Administration menu items
-- Based on: Missing Menu Permissions - Backend Implementation Guide & New Permissions Addition Guide
-- ============================================
-- This script inserts all missing permissions required for menu visibility
-- Uses ON DUPLICATE KEY UPDATE to safely handle existing permissions
-- Total: 35 new permissions (Operations: 15, Cashier: 7, Finance: 10, Reports: 6, Administration: 7)
-- ============================================

-- ============================================
-- OPERATIONS MODULE - Day Management Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('operations:day:open', 'Open Day', 'OPERATIONS', 'day', 'open', 'Permission to open a business day'),
('operations:day:close', 'Close Day', 'OPERATIONS', 'day', 'close', 'Permission to close a business day'),
('operations:day:view', 'View Day Status', 'OPERATIONS', 'day', 'view', 'Permission to view day opening/closing status')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- OPERATIONS MODULE - Drawer Management Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('operations:drawers:setup', 'Drawer Setup', 'OPERATIONS', 'drawers', 'setup', 'Permission to access drawer setup page (create/edit physical drawers)'),
('operations:drawers:manage', 'Drawer Management', 'OPERATIONS', 'drawers', 'manage', 'Permission to manage drawer assignments and float'),
('operations:drawers:view', 'View Drawers', 'OPERATIONS', 'drawers', 'view', 'Permission to view drawer information'),
('operations:drawers:assign', 'Assign Drawer Float', 'OPERATIONS', 'drawers', 'assign', 'Permission to assign float to drawers'),
('operations:drawers:approve', 'Approve Drawer Closing', 'OPERATIONS', 'drawers', 'approve', 'Permission to approve drawer closing requests'),
('operations:drawers:open', 'Open Drawer', 'OPERATIONS', 'drawers', 'open', 'Permission to open a drawer for a cashier'),
('operations:drawers:close', 'Close Drawer', 'OPERATIONS', 'drawers', 'close', 'Permission to close a drawer'),
('operations:drawers:adjust', 'Adjust Drawer Balance', 'OPERATIONS', 'drawers', 'adjust', 'Permission to adjust drawer balances'),
('operations:drawers:transfer', 'Transfer Between Drawers', 'OPERATIONS', 'drawers', 'transfer', 'Permission to transfer cash between drawers')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- OPERATIONS MODULE - Cash Movements Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('operations:cash-movements:view', 'View Cash Movements', 'OPERATIONS', 'cash-movements', 'view', 'Permission to view cash movements'),
('operations:cash-movements:create', 'Create Cash Movement', 'OPERATIONS', 'cash-movements', 'create', 'Permission to create cash movement entries'),
('operations:cash-movements:update', 'Update Cash Movement', 'OPERATIONS', 'cash-movements', 'update', 'Permission to update cash movement entries'),
('operations:cash-movements:delete', 'Delete Cash Movement', 'OPERATIONS', 'cash-movements', 'delete', 'Permission to delete cash movement entries'),
('operations:cash-movements:approve', 'Approve Cash Movement', 'OPERATIONS', 'cash-movements', 'approve', 'Permission to approve cash movement entries')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- CASHIER MODULE (MY DRAWER) - Drawer Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('cashier:drawer:view', 'View My Drawer', 'CASHIER', 'drawer', 'view', 'Permission to view own drawer summary and balance'),
('cashier:drawer:details', 'View Drawer Details', 'CASHIER', 'drawer', 'details', 'Permission to view detailed drawer information')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- CASHIER MODULE - Cash Operations Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('cashier:cash:in', 'Cash In', 'CASHIER', 'cash', 'in', 'Permission to record cash in (add money to drawer)'),
('cashier:cash:out', 'Cash Out', 'CASHIER', 'cash', 'out', 'Permission to record cash out (remove money from drawer)'),
('cashier:cash:view', 'View Cash Operations', 'CASHIER', 'cash', 'view', 'Permission to view cash in/out history')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- CASHIER MODULE - Day Close Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('cashier:day-close:submit', 'Submit Day Close', 'CASHIER', 'day-close', 'submit', 'Permission to submit end-of-day drawer closing request'),
('cashier:day-close:view', 'View Day Close Status', 'CASHIER', 'day-close', 'view', 'Permission to view day close submission status')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- FINANCE MODULE - Bank Accounts Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('finance:bank-accounts:view', 'View Bank Accounts', 'FINANCE', 'bank-accounts', 'view', 'Permission to view bank accounts list'),
('finance:bank-accounts:create', 'Create Bank Account', 'FINANCE', 'bank-accounts', 'create', 'Permission to create new bank accounts'),
('finance:bank-accounts:update', 'Update Bank Account', 'FINANCE', 'bank-accounts', 'update', 'Permission to update bank account information'),
('finance:bank-accounts:delete', 'Delete Bank Account', 'FINANCE', 'bank-accounts', 'delete', 'Permission to delete bank accounts'),
('finance:bank-accounts:manage', 'Manage Bank Accounts', 'FINANCE', 'bank-accounts', 'manage', 'Full bank account management access')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- FINANCE MODULE - Bank Transactions Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('finance:bank-transactions:view', 'View Bank Transactions', 'FINANCE', 'bank-transactions', 'view', 'Permission to view bank transactions'),
('finance:bank-transactions:create', 'Create Bank Transaction', 'FINANCE', 'bank-transactions', 'create', 'Permission to create bank transactions (deposits, withdrawals, transfers)'),
('finance:bank-transactions:update', 'Update Bank Transaction', 'FINANCE', 'bank-transactions', 'update', 'Permission to update bank transactions'),
('finance:bank-transactions:delete', 'Delete Bank Transaction', 'FINANCE', 'bank-transactions', 'delete', 'Permission to delete bank transactions'),
('finance:bank-transactions:manage', 'Manage Bank Transactions', 'FINANCE', 'bank-transactions', 'manage', 'Full bank transaction management access')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- REPORTS MODULE - Drawer Report Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('reports:drawer:view', 'View Drawer Report', 'REPORTS', 'drawer', 'view', 'Permission to view drawer activity and status report'),
('reports:drawer:export', 'Export Drawer Report', 'REPORTS', 'drawer', 'export', 'Permission to export drawer report')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- REPORTS MODULE - Currency Inventory Report Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('reports:currency-inventory:view', 'View Currency Inventory Report', 'REPORTS', 'currency-inventory', 'view', 'Permission to view currency inventory report'),
('reports:currency-inventory:export', 'Export Currency Inventory Report', 'REPORTS', 'currency-inventory', 'export', 'Permission to export currency inventory report')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- REPORTS MODULE - Day Close Report Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('reports:day-close:view', 'View Day Close Report', 'REPORTS', 'day-close', 'view', 'Permission to view day close report'),
('reports:day-close:export', 'Export Day Close Report', 'REPORTS', 'day-close', 'export', 'Permission to export day close report')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- ADMINISTRATION MODULE - Approvals Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('admin:approvals:view', 'View Approvals', 'ADMIN', 'approvals', 'view', 'Permission to view approval requests and pending approvals'),
('admin:approvals:approve', 'Approve Requests', 'ADMIN', 'approvals', 'approve', 'Permission to approve pending requests'),
('admin:approvals:reject', 'Reject Requests', 'ADMIN', 'approvals', 'reject', 'Permission to reject pending requests'),
('admin:approvals:manage', 'Manage Approvals', 'ADMIN', 'approvals', 'manage', 'Full approval management access')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- ADMINISTRATION MODULE - Audit Trail Permissions
-- ============================================
INSERT INTO permissions (code, name, module, resource, action, description) VALUES
('admin:audit:view', 'View Audit Trail', 'ADMIN', 'audit', 'view', 'Permission to view system audit trail'),
('admin:audit-trail:view', 'View Audit Trail', 'ADMIN', 'audit-trail', 'view', 'Permission to view system audit trail (alternative code)'),
('admin:audit-trail:export', 'Export Audit Trail', 'ADMIN', 'audit-trail', 'export', 'Permission to export audit trail')
ON DUPLICATE KEY UPDATE 
  name=VALUES(name),
  module=VALUES(module),
  resource=VALUES(resource),
  action=VALUES(action),
  description=VALUES(description);

-- ============================================
-- VERIFICATION QUERIES
-- ============================================
-- Run these queries after executing the migration to verify all permissions were created

-- Check Operations module permissions
-- SELECT code, name, module, resource, action FROM permissions WHERE module = 'OPERATIONS' ORDER BY resource, action;

-- Check Cashier module permissions
-- SELECT code, name, module, resource, action FROM permissions WHERE module = 'CASHIER' ORDER BY resource, action;

-- Check Finance module permissions
-- SELECT code, name, module, resource, action FROM permissions WHERE module = 'FINANCE' AND resource IN ('bank-accounts', 'bank-transactions') ORDER BY resource, action;

-- Check Reports module permissions
-- SELECT code, name, module, resource, action FROM permissions WHERE module = 'REPORTS' AND resource IN ('drawer', 'currency-inventory', 'day-close') ORDER BY resource, action;

-- Check Administration module permissions
-- SELECT code, name, module, resource, action FROM permissions WHERE module = 'ADMIN' AND resource IN ('approvals', 'audit', 'audit-trail') ORDER BY resource, action;

-- Count permissions by module
-- SELECT module, COUNT(*) as permission_count FROM permissions WHERE module IN ('OPERATIONS', 'CASHIER', 'FINANCE', 'REPORTS', 'ADMIN') GROUP BY module ORDER BY module;

-- ============================================
-- NOTES
-- ============================================
-- After running this migration:
-- 1. Verify all permissions were created using the queries above
-- 2. Assign permissions to appropriate roles (see role_permissions table)
-- 3. Test menu visibility with different user roles
-- 4. Update menu_items table if using dynamic menu system
