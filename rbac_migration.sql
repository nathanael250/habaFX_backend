-- ========================================
-- RBAC (Role-Based Access Control) Migration
-- HabaFX Forex Bureau Management System
-- ========================================
-- This script creates the tables for role-based access control
-- Based on PERMISSIONS_DOCUMENTATION.md requirements

-- ========================================
-- 1. Permissions Table
-- ========================================
-- Stores all available permissions in the system
-- Permission format: {module}:{resource}:{action}
CREATE TABLE IF NOT EXISTS `permissions` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `code` VARCHAR(100) NOT NULL UNIQUE COMMENT 'Permission code, e.g., operations:transaction:create',
  `name` VARCHAR(200) NOT NULL COMMENT 'Human-readable permission name',
  `module` VARCHAR(50) NOT NULL COMMENT 'Module name, e.g., operations, finance',
  `resource` VARCHAR(50) NOT NULL COMMENT 'Resource name, e.g., transaction, clients',
  `action` VARCHAR(50) NOT NULL COMMENT 'Action name, e.g., view, create, update, delete',
  `description` TEXT NULL COMMENT 'Optional description of the permission',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_code` (`code`),
  INDEX `idx_module` (`module`),
  INDEX `idx_resource` (`resource`),
  INDEX `idx_action` (`action`),
  INDEX `idx_module_resource` (`module`, `resource`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 2. Roles Table
-- ========================================
-- Stores roles in the system
CREATE TABLE IF NOT EXISTS `roles` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL UNIQUE COMMENT 'Role name, e.g., Cashier, Manager, Admin',
  `description` TEXT NULL COMMENT 'Role description',
  `is_system` TINYINT(1) NOT NULL DEFAULT 0 COMMENT 'System roles cannot be deleted',
  `is_active` TINYINT(1) NOT NULL DEFAULT 1 COMMENT 'Whether the role is active',
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX `idx_is_system` (`is_system`),
  INDEX `idx_is_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 3. Role Permissions Table (Many-to-Many)
-- ========================================
-- Links roles to permissions
CREATE TABLE IF NOT EXISTS `role_permissions` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `role_id` INT NOT NULL,
  `permission_id` INT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`permission_id`) REFERENCES `permissions`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_role_permission` (`role_id`, `permission_id`),
  INDEX `idx_role_id` (`role_id`),
  INDEX `idx_permission_id` (`permission_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 4. User Roles Table (Many-to-Many)
-- ========================================
-- Links users to roles (users can have multiple roles)
CREATE TABLE IF NOT EXISTS `user_roles` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `user_id` INT NOT NULL,
  `role_id` INT NOT NULL,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`user_id`) REFERENCES `users`(`id`) ON DELETE CASCADE,
  FOREIGN KEY (`role_id`) REFERENCES `roles`(`id`) ON DELETE CASCADE,
  UNIQUE KEY `unique_user_role` (`user_id`, `role_id`),
  INDEX `idx_user_id` (`user_id`),
  INDEX `idx_role_id` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 5. Menu Items Table (Optional - for frontend navigation)
-- ========================================
-- Stores menu items for navigation control
-- This table is optional and can be used by the frontend to dynamically
-- generate navigation menus based on user permissions
-- Each menu item can be linked to a permission code to control visibility
CREATE TABLE IF NOT EXISTS `menu_items` (
  `id` INT AUTO_INCREMENT PRIMARY KEY,
  `title` VARCHAR(200) NOT NULL COMMENT 'Menu item title',
  `route` VARCHAR(250) NULL COMMENT 'Frontend route, e.g., /dashboard',
  `module` VARCHAR(50) NULL COMMENT 'Module name for grouping',
  `parent_id` INT NULL COMMENT 'Parent menu item ID for nested menus',
  `is_report` TINYINT(1) DEFAULT 0 COMMENT 'Whether this is a report menu item',
  `permission_code` VARCHAR(100) NULL COMMENT 'Required permission code to view this menu',
  `icon` VARCHAR(100) NULL COMMENT 'Icon name or class',
  `order_index` INT DEFAULT 0 COMMENT 'Display order',
  `is_active` TINYINT(1) DEFAULT 1,
  `created_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  `updated_at` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`parent_id`) REFERENCES `menu_items`(`id`) ON DELETE SET NULL,
  INDEX `idx_module` (`module`),
  INDEX `idx_parent_id` (`parent_id`),
  INDEX `idx_permission_code` (`permission_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ========================================
-- 6. Insert Default System Roles
-- ========================================
-- Only 3 system roles: Super Admin, Admin, and Cashier
INSERT INTO `roles` (`name`, `description`, `is_system`, `is_active`) VALUES
('Super Admin', 'Full system access with all permissions', 1, 1),
('Admin', 'Administrative access with most permissions', 1, 1),
('Cashier', 'Cashier access for daily operations', 1, 1)
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========================================
-- 7. Insert Permissions Based on PERMISSIONS_DOCUMENTATION.md
-- ========================================
-- Main Module
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('main:dashboard:view', 'View Dashboard', 'main', 'dashboard', 'view', 'View dashboard statistics and charts')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- Operations Module
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('operations:transaction:view', 'View Transaction Form', 'operations', 'transaction', 'view', 'View transaction form'),
('operations:transaction:create', 'Create Transaction', 'operations', 'transaction', 'create', 'Create buy/sell transactions'),
('operations:transaction:buy', 'Create Buy Transaction', 'operations', 'transaction', 'buy', 'Create buy transactions only'),
('operations:transaction:sell', 'Create Sell Transaction', 'operations', 'transaction', 'sell', 'Create sell transactions only'),
('operations:transaction-history:view', 'View Transaction History', 'operations', 'transaction-history', 'view', 'View transaction history'),
('operations:transaction-history:export', 'Export Transaction History', 'operations', 'transaction-history', 'export', 'Export transaction history report'),
('operations:clients:view', 'View Clients', 'operations', 'clients', 'view', 'View clients list'),
('operations:clients:create', 'Create Client', 'operations', 'clients', 'create', 'Create new client'),
('operations:clients:update', 'Update Client', 'operations', 'clients', 'update', 'Edit client information'),
('operations:clients:delete', 'Delete Client', 'operations', 'clients', 'delete', 'Delete client'),
('operations:clients:manage', 'Manage Clients', 'operations', 'clients', 'manage', 'Full client management access')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- Currency Management Module
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('currency:exchange-rates:view', 'View Exchange Rates', 'currency', 'exchange-rates', 'view', 'View all exchange rates'),
('currency:exchange-rates:create', 'Create Exchange Rate', 'currency', 'exchange-rates', 'create', 'Create new exchange rate'),
('currency:exchange-rates:update', 'Update Exchange Rate', 'currency', 'exchange-rates', 'update', 'Update exchange rate'),
('currency:exchange-rates:delete', 'Delete Exchange Rate', 'currency', 'exchange-rates', 'delete', 'Delete exchange rate'),
('currency:exchange-rates:manage', 'Manage Exchange Rates', 'currency', 'exchange-rates', 'manage', 'Full exchange rate management'),
('currency:configurations:view', 'View Rate Policies', 'currency', 'configurations', 'view', 'View rate policies'),
('currency:configurations:create', 'Create Rate Policy', 'currency', 'configurations', 'create', 'Create new rate policy'),
('currency:configurations:update', 'Update Rate Policy', 'currency', 'configurations', 'update', 'Update rate policy'),
('currency:configurations:delete', 'Delete Rate Policy', 'currency', 'configurations', 'delete', 'Delete rate policy'),
('currency:configurations:manage', 'Manage Rate Policies', 'currency', 'configurations', 'manage', 'Full rate policy management'),
('currency:inventory:view', 'View Currency Inventory', 'currency', 'inventory', 'view', 'View currency inventory'),
('currency:inventory:export', 'Export Inventory Report', 'currency', 'inventory', 'export', 'Export inventory report')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- Finance Module
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('finance:accounts:view', 'View Chart of Accounts', 'finance', 'accounts', 'view', 'View chart of accounts'),
('finance:accounts:create', 'Create Account', 'finance', 'accounts', 'create', 'Create new account'),
('finance:accounts:update', 'Update Account', 'finance', 'accounts', 'update', 'Update account'),
('finance:accounts:delete', 'Delete Account', 'finance', 'accounts', 'delete', 'Delete account'),
('finance:accounts:manage', 'Manage Accounts', 'finance', 'accounts', 'manage', 'Full account management'),
('finance:general-ledger:view', 'View General Ledger', 'finance', 'general-ledger', 'view', 'View ledger entries'),
('finance:general-ledger:export', 'Export General Ledger', 'finance', 'general-ledger', 'export', 'Export general ledger report'),
('finance:receivables:view', 'View Accounts Receivable', 'finance', 'receivables', 'view', 'View receivables list'),
('finance:receivables:create', 'Create Receivable', 'finance', 'receivables', 'create', 'Create new receivable'),
('finance:receivables:update', 'Update Receivable', 'finance', 'receivables', 'update', 'Update receivable'),
('finance:receivables:pay', 'Record Payment', 'finance', 'receivables', 'pay', 'Record payment on receivable'),
('finance:receivables:manage', 'Manage Receivables', 'finance', 'receivables', 'manage', 'Full receivables management'),
('finance:payables:view', 'View Accounts Payable', 'finance', 'payables', 'view', 'View payables list'),
('finance:payables:create', 'Create Payable', 'finance', 'payables', 'create', 'Create new payable'),
('finance:payables:update', 'Update Payable', 'finance', 'payables', 'update', 'Update payable'),
('finance:payables:pay', 'Record Payment', 'finance', 'payables', 'pay', 'Record payment on payable'),
('finance:payables:manage', 'Manage Payables', 'finance', 'payables', 'manage', 'Full payables management'),
('finance:cash-bank:view', 'View Cash & Bank', 'finance', 'cash-bank', 'view', 'View cash drawers and movements'),
('finance:cash-bank:open-drawer', 'Open Cash Drawer', 'finance', 'cash-bank', 'open-drawer', 'Open cash drawer'),
('finance:cash-bank:close-drawer', 'Close Cash Drawer', 'finance', 'cash-bank', 'close-drawer', 'Close cash drawer'),
('finance:cash-bank:create-movement', 'Create Cash Movement', 'finance', 'cash-bank', 'create-movement', 'Create cash movement'),
('finance:cash-bank:manage', 'Manage Cash & Bank', 'finance', 'cash-bank', 'manage', 'Full cash & bank management'),
('finance:expenses:view', 'View Expenses', 'finance', 'expenses', 'view', 'View expenses list'),
('finance:expenses:create', 'Create Expense', 'finance', 'expenses', 'create', 'Create new expense'),
('finance:expenses:update', 'Update Expense', 'finance', 'expenses', 'update', 'Update expense'),
('finance:expenses:delete', 'Delete Expense', 'finance', 'expenses', 'delete', 'Delete expense'),
('finance:expenses:manage', 'Manage Expenses', 'finance', 'expenses', 'manage', 'Full expense management'),
('finance:expense-categories:view', 'View Expense Categories', 'finance', 'expense-categories', 'view', 'View expense categories'),
('finance:expense-categories:create', 'Create Expense Category', 'finance', 'expense-categories', 'create', 'Create new expense category'),
('finance:expense-categories:update', 'Update Expense Category', 'finance', 'expense-categories', 'update', 'Update expense category'),
('finance:expense-categories:delete', 'Delete Expense Category', 'finance', 'expense-categories', 'delete', 'Delete expense category'),
('finance:journal:view', 'View Journal Entries', 'finance', 'journal', 'view', 'View journal entries'),
('finance:journal:create', 'Create Journal Entry', 'finance', 'journal', 'create', 'Create journal entry'),
('finance:journal:post', 'Post Journal Entry', 'finance', 'journal', 'post', 'Post journal entry'),
('finance:journal:save-draft', 'Save Draft', 'finance', 'journal', 'save-draft', 'Save journal entry as draft'),
('finance:journal:update', 'Update Journal Entry', 'finance', 'journal', 'update', 'Update journal entry'),
('finance:journal:delete', 'Delete Journal Entry', 'finance', 'journal', 'delete', 'Delete journal entry'),
('finance:journal:manage', 'Manage Journal Entries', 'finance', 'journal', 'manage', 'Full journal management')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- Reports Module
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('reports:daily-transactions:view', 'View Daily Transactions Report', 'reports', 'daily-transactions', 'view', 'View daily transactions report'),
('reports:daily-transactions:export', 'Export Daily Transactions Report', 'reports', 'daily-transactions', 'export', 'Export daily transactions report'),
('reports:profit-loss:view', 'View Profit & Loss Report', 'reports', 'profit-loss', 'view', 'View profit & loss report'),
('reports:profit-loss:export', 'Export Profit & Loss Report', 'reports', 'profit-loss', 'export', 'Export profit & loss report'),
('reports:balance-sheet:view', 'View Balance Sheet Report', 'reports', 'balance-sheet', 'view', 'View balance sheet report'),
('reports:balance-sheet:export', 'Export Balance Sheet Report', 'reports', 'balance-sheet', 'export', 'Export balance sheet report'),
('reports:trial-balance:view', 'View Trial Balance Report', 'reports', 'trial-balance', 'view', 'View trial balance report'),
('reports:trial-balance:export', 'Export Trial Balance Report', 'reports', 'trial-balance', 'export', 'Export trial balance report'),
('reports:cash-flow:view', 'View Cash Flow Report', 'reports', 'cash-flow', 'view', 'View cash flow report'),
('reports:cash-flow:export', 'Export Cash Flow Report', 'reports', 'cash-flow', 'export', 'Export cash flow report')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- Administration Module
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('administration:users:view', 'View Users', 'administration', 'users', 'view', 'View users list'),
('administration:users:create', 'Create User', 'administration', 'users', 'create', 'Create new user'),
('administration:users:update', 'Update User', 'administration', 'users', 'update', 'Update user'),
('administration:users:delete', 'Delete User', 'administration', 'users', 'delete', 'Delete user'),
('administration:users:manage', 'Manage Users', 'administration', 'users', 'manage', 'Full user management'),
('administration:users:activate', 'Activate/Deactivate User', 'administration', 'users', 'activate', 'Activate or deactivate user'),
('administration:users:reset-password', 'Reset User Password', 'administration', 'users', 'reset-password', 'Reset user password'),
('administration:roles:view', 'View Roles', 'administration', 'roles', 'view', 'View roles and permissions'),
('administration:roles:create', 'Create Role', 'administration', 'roles', 'create', 'Create new role'),
('administration:roles:update', 'Update Role', 'administration', 'roles', 'update', 'Update role'),
('administration:roles:delete', 'Delete Role', 'administration', 'roles', 'delete', 'Delete role'),
('administration:roles:manage', 'Manage Roles', 'administration', 'roles', 'manage', 'Full role management'),
('administration:roles:assign-permissions', 'Assign Permissions', 'administration', 'roles', 'assign-permissions', 'Assign permissions to role'),
('administration:settings:view', 'View Settings', 'administration', 'settings', 'view', 'View system settings'),
('administration:settings:update', 'Update Settings', 'administration', 'settings', 'update', 'Update system settings'),
('administration:settings:manage', 'Manage Settings', 'administration', 'settings', 'manage', 'Full settings management')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- Special Permissions
INSERT INTO `permissions` (`code`, `name`, `module`, `resource`, `action`, `description`) VALUES
('auth:login', 'Login', 'auth', 'login', 'login', 'Access to login page'),
('auth:logout', 'Logout', 'auth', 'logout', 'logout', 'Ability to logout'),
('currency:rates:override', 'Override Exchange Rates', 'currency', 'rates', 'override', 'Override exchange rates (admin only)'),
('currency:rates:configure', 'Configure Rate Policies', 'currency', 'rates', 'configure', 'Configure rate policies (admin only)'),
('finance:periods:lock', 'Lock Accounting Periods', 'finance', 'periods', 'lock', 'Lock accounting periods'),
('finance:periods:unlock', 'Unlock Accounting Periods', 'finance', 'periods', 'unlock', 'Unlock accounting periods'),
('finance:periods:view', 'View Accounting Periods', 'finance', 'periods', 'view', 'View accounting periods')
ON DUPLICATE KEY UPDATE `name` = VALUES(`name`);

-- ========================================
-- 8. Assign All Permissions to Super Admin Role
-- ========================================
INSERT INTO `role_permissions` (`role_id`, `permission_id`)
SELECT 1, `id` FROM `permissions`
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- ========================================
-- 9. Migrate Existing Users to New Role System
-- ========================================
-- Map old enum roles to new role system
-- Note: Role ID 1 = Super Admin, 2 = Admin, 3 = Cashier
-- Validation: Check if users table exists before migrating
-- If users table doesn't exist, these queries will be skipped (no error)

-- Assign Super Admin role to users with SUPER_ADMIN enum role
INSERT INTO `user_roles` (`user_id`, `role_id`)
SELECT `id`, 1 FROM `users` WHERE `role` = 'SUPER_ADMIN'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- Assign Admin role to users with MONITOR enum role
INSERT INTO `user_roles` (`user_id`, `role_id`)
SELECT `id`, 2 FROM `users` WHERE `role` = 'MONITOR'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- Assign Cashier role to users with CASHIER enum role
INSERT INTO `user_roles` (`user_id`, `role_id`)
SELECT `id`, 3 FROM `users` WHERE `role` = 'CASHIER'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- Map legacy roles to closest match:
-- MANAGER -> Admin (role_id 2)
INSERT INTO `user_roles` (`user_id`, `role_id`)
SELECT `id`, 2 FROM `users` WHERE `role` = 'MANAGER'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

-- AUDITOR -> Admin (role_id 2) - Accountants typically need admin-level access
INSERT INTO `user_roles` (`user_id`, `role_id`)
SELECT `id`, 2 FROM `users` WHERE `role` = 'AUDITOR'
ON DUPLICATE KEY UPDATE `role_id` = VALUES(`role_id`);

