-- ============================================
-- Migration: Assign Menu Permissions to Roles
-- Date: 2026-01-27
-- Description: Assigns the newly added menu permissions to appropriate roles
-- Prerequisites: Run migration_add_menu_permissions.sql first
-- ============================================
-- This script assigns permissions to roles based on recommended role configurations
-- Adjust role IDs based on your actual role setup
-- ============================================

-- ============================================
-- STEP 1: Identify Role IDs
-- ============================================
-- First, check your role IDs:
-- SELECT id, name FROM roles ORDER BY id;
-- 
-- Common role IDs (adjust based on your setup):
-- 1 = Super Admin (should have all permissions - handled separately)
-- 2 = Admin/Manager
-- 3 = Cashier

-- ============================================
-- STEP 2: Assign Cashier Permissions to Cashier Role
-- ============================================
-- Replace {cashier_role_id} with the actual Cashier role ID (typically 3)
-- These permissions allow cashiers to:
-- - View their own drawer
-- - Record cash in/out
-- - Submit day close requests

INSERT INTO role_permissions (role_id, permission_id)
SELECT 
    3 as role_id,  -- Replace with actual Cashier role ID
    p.id as permission_id
FROM permissions p
WHERE p.code IN (
    'cashier:drawer:view',
    'cashier:drawer:details',
    'cashier:cash:in',
    'cashier:cash:out',
    'cashier:cash:view',
    'cashier:day-close:submit',
    'cashier:day-close:view'
)
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- ============================================
-- STEP 3: Assign Operations Permissions to Manager/Admin Role
-- ============================================
-- Replace {manager_role_id} with the actual Manager/Admin role ID (typically 2)
-- These permissions allow managers to:
-- - Open and close business days
-- - Manage drawers (setup, assign, approve)
-- - View and manage cash movements
-- - Manage bank accounts and transactions
-- - View reports
-- - Manage approvals and audit trail

INSERT INTO role_permissions (role_id, permission_id)
SELECT 
    2 as role_id,  -- Replace with actual Manager/Admin role ID
    p.id as permission_id
FROM permissions p
WHERE p.code IN (
    -- Day Management
    'operations:day:open',
    'operations:day:close',
    'operations:day:view',
    -- Drawer Management
    'operations:drawers:setup',
    'operations:drawers:manage',
    'operations:drawers:view',
    'operations:drawers:assign',
    'operations:drawers:approve',
    'operations:drawers:open',
    'operations:drawers:close',
    'operations:drawers:adjust',
    'operations:drawers:transfer',
    -- Cash Movements
    'operations:cash-movements:view',
    'operations:cash-movements:create',
    'operations:cash-movements:update',
    'operations:cash-movements:delete',
    'operations:cash-movements:approve',
    -- Finance: Bank Accounts
    'finance:bank-accounts:view',
    'finance:bank-accounts:create',
    'finance:bank-accounts:update',
    'finance:bank-accounts:delete',
    'finance:bank-accounts:manage',
    -- Finance: Bank Transactions
    'finance:bank-transactions:view',
    'finance:bank-transactions:create',
    'finance:bank-transactions:update',
    'finance:bank-transactions:delete',
    'finance:bank-transactions:manage',
    -- Reports
    'reports:drawer:view',
    'reports:drawer:export',
    'reports:currency-inventory:view',
    'reports:currency-inventory:export',
    'reports:day-close:view',
    'reports:day-close:export',
    -- Administration: Approvals
    'admin:approvals:view',
    'admin:approvals:approve',
    'admin:approvals:reject',
    'admin:approvals:manage',
    -- Administration: Audit Trail
    'admin:audit:view',
    'admin:audit-trail:view',
    'admin:audit-trail:export'
)
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- ============================================
-- STEP 4: Assign All Permissions to Super Admin Role
-- ============================================
-- Super Admin should have all permissions
-- Replace {super_admin_role_id} with the actual Super Admin role ID (typically 1)

INSERT INTO role_permissions (role_id, permission_id)
SELECT 
    1 as role_id,  -- Replace with actual Super Admin role ID
    p.id as permission_id
FROM permissions p
WHERE p.code IN (
    -- Day Management
    'operations:day:open',
    'operations:day:close',
    'operations:day:view',
    -- Drawer Management
    'operations:drawers:setup',
    'operations:drawers:manage',
    'operations:drawers:view',
    'operations:drawers:assign',
    'operations:drawers:approve',
    'operations:drawers:open',
    'operations:drawers:close',
    'operations:drawers:adjust',
    'operations:drawers:transfer',
    -- Cash Movements
    'operations:cash-movements:view',
    'operations:cash-movements:create',
    'operations:cash-movements:update',
    'operations:cash-movements:delete',
    'operations:cash-movements:approve',
    -- Cashier Permissions (Super Admin can do everything)
    'cashier:drawer:view',
    'cashier:drawer:details',
    'cashier:cash:in',
    'cashier:cash:out',
    'cashier:cash:view',
    'cashier:day-close:submit',
    'cashier:day-close:view',
    -- Finance: Bank Accounts
    'finance:bank-accounts:view',
    'finance:bank-accounts:create',
    'finance:bank-accounts:update',
    'finance:bank-accounts:delete',
    'finance:bank-accounts:manage',
    -- Finance: Bank Transactions
    'finance:bank-transactions:view',
    'finance:bank-transactions:create',
    'finance:bank-transactions:update',
    'finance:bank-transactions:delete',
    'finance:bank-transactions:manage',
    -- Reports
    'reports:drawer:view',
    'reports:drawer:export',
    'reports:currency-inventory:view',
    'reports:currency-inventory:export',
    'reports:day-close:view',
    'reports:day-close:export',
    -- Administration: Approvals
    'admin:approvals:view',
    'admin:approvals:approve',
    'admin:approvals:reject',
    'admin:approvals:manage',
    -- Administration: Audit Trail
    'admin:audit:view',
    'admin:audit-trail:view',
    'admin:audit-trail:export'
)
ON DUPLICATE KEY UPDATE role_id=VALUES(role_id);

-- ============================================
-- VERIFICATION QUERIES
-- ============================================
-- Run these queries to verify permissions were assigned correctly

-- Check Cashier role permissions
-- SELECT r.name as role_name, p.code, p.name as permission_name
-- FROM roles r
-- JOIN role_permissions rp ON r.id = rp.role_id
-- JOIN permissions p ON rp.permission_id = p.id
-- WHERE r.name = 'Cashier' AND p.module IN ('CASHIER', 'OPERATIONS')
-- ORDER BY p.module, p.resource, p.action;

-- Check Manager/Admin role permissions
-- SELECT r.name as role_name, p.code, p.name as permission_name
-- FROM roles r
-- JOIN role_permissions rp ON r.id = rp.role_id
-- JOIN permissions p ON rp.permission_id = p.id
-- WHERE r.name IN ('Admin', 'Manager') 
-- AND p.module IN ('OPERATIONS', 'FINANCE', 'REPORTS', 'ADMIN')
-- ORDER BY p.module, p.resource, p.action;

-- Check Finance permissions for Manager/Admin
-- SELECT r.name as role_name, p.code, p.name as permission_name
-- FROM roles r
-- JOIN role_permissions rp ON r.id = rp.role_id
-- JOIN permissions p ON rp.permission_id = p.id
-- WHERE r.name IN ('Admin', 'Manager') 
-- AND p.module = 'FINANCE' AND p.resource IN ('bank-accounts', 'bank-transactions')
-- ORDER BY p.resource, p.action;

-- Check Reports permissions for Manager/Admin
-- SELECT r.name as role_name, p.code, p.name as permission_name
-- FROM roles r
-- JOIN role_permissions rp ON r.id = rp.role_id
-- JOIN permissions p ON rp.permission_id = p.id
-- WHERE r.name IN ('Admin', 'Manager') 
-- AND p.module = 'REPORTS'
-- ORDER BY p.resource, p.action;

-- Check Administration permissions for Manager/Admin
-- SELECT r.name as role_name, p.code, p.name as permission_name
-- FROM roles r
-- JOIN role_permissions rp ON r.id = rp.role_id
-- JOIN permissions p ON rp.permission_id = p.id
-- WHERE r.name IN ('Admin', 'Manager') 
-- AND p.module = 'ADMIN' AND p.resource IN ('approvals', 'audit', 'audit-trail')
-- ORDER BY p.resource, p.action;

-- Count permissions per role
-- SELECT r.name as role_name, COUNT(rp.permission_id) as permission_count
-- FROM roles r
-- LEFT JOIN role_permissions rp ON r.id = rp.role_id
-- GROUP BY r.id, r.name
-- ORDER BY r.name;

-- ============================================
-- NOTES
-- ============================================
-- 1. Adjust role IDs (1, 2, 3) based on your actual role setup
-- 2. Super Admin typically bypasses permission checks via isSuperAdmin flag
-- 3. You may want to create additional roles (e.g., Supervisor) with specific permission sets
-- 4. Test menu visibility after assigning permissions
-- 5. Consider creating a role hierarchy if needed
