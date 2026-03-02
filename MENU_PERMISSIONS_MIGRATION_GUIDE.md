# Menu Permissions Migration Guide

## Overview

This guide provides SQL migration scripts to add missing permissions for the **Operations** and **My Drawer (Cashier)** menu sections. These permissions are required for role-based access control (RBAC) to properly restrict menu visibility and functionality.

## Files Created

1. **`migration_add_menu_permissions.sql`** - Inserts all missing permissions into the `permissions` table
2. **`migration_assign_menu_permissions_to_roles.sql`** - Assigns the new permissions to appropriate roles

## Quick Start

### Step 1: Add Missing Permissions

Run the first migration script to insert all missing permissions:

```bash
mysql -u your_username -p haba_fx_bm < migration_add_menu_permissions.sql
```

Or execute it directly in your MySQL client:

```sql
SOURCE migration_add_menu_permissions.sql;
```

### Step 2: Verify Permissions Were Created

Check that all permissions were inserted:

```sql
-- Check Operations module permissions
SELECT code, name, module, resource, action 
FROM permissions 
WHERE module = 'OPERATIONS' 
ORDER BY resource, action;

-- Check Cashier module permissions
SELECT code, name, module, resource, action 
FROM permissions 
WHERE module = 'CASHIER' 
ORDER BY resource, action;

-- Check Finance module permissions
SELECT code, name, module, resource, action 
FROM permissions 
WHERE module = 'FINANCE' AND resource IN ('bank-accounts', 'bank-transactions')
ORDER BY resource, action;

-- Check Reports module permissions
SELECT code, name, module, resource, action 
FROM permissions 
WHERE module = 'REPORTS' AND resource IN ('drawer', 'currency-inventory', 'day-close')
ORDER BY resource, action;

-- Check Administration module permissions
SELECT code, name, module, resource, action 
FROM permissions 
WHERE module = 'ADMIN' AND resource IN ('approvals', 'audit', 'audit-trail')
ORDER BY resource, action;

-- Count permissions by module
SELECT module, COUNT(*) as permission_count 
FROM permissions 
WHERE module IN ('OPERATIONS', 'CASHIER', 'FINANCE', 'REPORTS', 'ADMIN') 
GROUP BY module 
ORDER BY module;
```

### Step 3: Assign Permissions to Roles

**Important:** Before running the assignment script, identify your role IDs:

```sql
SELECT id, name FROM roles ORDER BY id;
```

Then edit `migration_assign_menu_permissions_to_roles.sql` and replace the role IDs (1, 2, 3) with your actual role IDs:

- `1` = Super Admin role ID
- `2` = Manager/Admin role ID  
- `3` = Cashier role ID

After updating the role IDs, run the assignment script:

```bash
mysql -u your_username -p haba_fx_bm < migration_assign_menu_permissions_to_roles.sql
```

### Step 4: Verify Role Permissions

Verify that permissions were assigned correctly:

```sql
-- Check Cashier role permissions
SELECT r.name as role_name, p.code, p.name as permission_name
FROM roles r
JOIN role_permissions rp ON r.id = rp.role_id
JOIN permissions p ON rp.permission_id = p.id
WHERE r.name = 'Cashier' AND p.module IN ('CASHIER', 'OPERATIONS')
ORDER BY p.module, p.resource, p.action;

-- Check Manager/Admin role permissions
SELECT r.name as role_name, p.code, p.name as permission_name
FROM roles r
JOIN role_permissions rp ON r.id = rp.role_id
JOIN permissions p ON rp.permission_id = p.id
WHERE r.name IN ('Admin', 'Manager') AND p.module = 'OPERATIONS'
ORDER BY p.resource, p.action;
```

## Permissions Added

**Total: 35 new permissions**

### Operations Module (15 permissions)

#### Day Management (3 permissions)
- `operations:day:open` - Open Day
- `operations:day:close` - Close Day
- `operations:day:view` - View Day Status

#### Drawer Management (9 permissions)
- `operations:drawers:setup` - Drawer Setup
- `operations:drawers:manage` - Drawer Management
- `operations:drawers:view` - View Drawers
- `operations:drawers:assign` - Assign Drawer Float
- `operations:drawers:approve` - Approve Drawer Closing
- `operations:drawers:open` - Open Drawer
- `operations:drawers:close` - Close Drawer
- `operations:drawers:adjust` - Adjust Drawer Balance
- `operations:drawers:transfer` - Transfer Between Drawers

#### Cash Movements (5 permissions)
- `operations:cash-movements:view` - View Cash Movements
- `operations:cash-movements:create` - Create Cash Movement
- `operations:cash-movements:update` - Update Cash Movement
- `operations:cash-movements:delete` - Delete Cash Movement
- `operations:cash-movements:approve` - Approve Cash Movement

### Cashier Module (7 permissions)

#### Drawer Operations (2 permissions)
- `cashier:drawer:view` - View My Drawer
- `cashier:drawer:details` - View Drawer Details

#### Cash Operations (3 permissions)
- `cashier:cash:in` - Cash In
- `cashier:cash:out` - Cash Out
- `cashier:cash:view` - View Cash Operations

#### Day Close (2 permissions)
- `cashier:day-close:submit` - Submit Day Close
- `cashier:day-close:view` - View Day Close Status

### Finance Module (10 permissions)

#### Bank Accounts (5 permissions)
- `finance:bank-accounts:view` - View Bank Accounts
- `finance:bank-accounts:create` - Create Bank Account
- `finance:bank-accounts:update` - Update Bank Account
- `finance:bank-accounts:delete` - Delete Bank Account
- `finance:bank-accounts:manage` - Manage Bank Accounts

#### Bank Transactions (5 permissions)
- `finance:bank-transactions:view` - View Bank Transactions
- `finance:bank-transactions:create` - Create Bank Transaction
- `finance:bank-transactions:update` - Update Bank Transaction
- `finance:bank-transactions:delete` - Delete Bank Transaction
- `finance:bank-transactions:manage` - Manage Bank Transactions

### Reports Module (6 permissions)

#### Drawer Report (2 permissions)
- `reports:drawer:view` - View Drawer Report
- `reports:drawer:export` - Export Drawer Report

#### Currency Inventory Report (2 permissions)
- `reports:currency-inventory:view` - View Currency Inventory Report
- `reports:currency-inventory:export` - Export Currency Inventory Report

#### Day Close Report (2 permissions)
- `reports:day-close:view` - View Day Close Report
- `reports:day-close:export` - Export Day Close Report

### Administration Module (7 permissions)

#### Approvals (4 permissions)
- `admin:approvals:view` - View Approvals
- `admin:approvals:approve` - Approve Requests
- `admin:approvals:reject` - Reject Requests
- `admin:approvals:manage` - Manage Approvals

#### Audit Trail (3 permissions)
- `admin:audit:view` - View Audit Trail
- `admin:audit-trail:view` - View Audit Trail (alternative code)
- `admin:audit-trail:export` - Export Audit Trail

**Total: 35 new permissions**

## Menu Item to Permission Mapping

### Operations Section

| Menu Item | Route | Permission Code |
|-----------|-------|-----------------|
| Open Day | `/operations/day-opening` | `operations:day:open` |
| Close Day | `/operations/day-closing` | `operations:day:close` |
| Drawer Setup | `/operations/drawer-setup` | `operations:drawers:setup` |
| Drawer Management | `/operations/drawers` | `operations:drawers:manage` |
| Cash Movements | `/operations/cash-movements` | `operations:cash-movements:view` |

### Finance Section

| Menu Item | Route | Permission Code |
|-----------|-------|-----------------|
| Bank Accounts | `/finance/bank-accounts` | `finance:bank-accounts:view` |
| Bank Transactions | `/finance/bank-transactions` | `finance:bank-transactions:view` |

### Reports Section

| Menu Item | Route | Permission Code |
|-----------|-------|-----------------|
| Drawer Report | `/reports/drawer-report` | `reports:drawer:view` |
| Currency Inventory Report | `/reports/currency-inventory-report` | `reports:currency-inventory:view` |
| Day Close Report | `/reports/day-close-report` | `reports:day-close:view` |

### Administration Section

| Menu Item | Route | Permission Code | Note |
|-----------|-------|-----------------|------|
| Approvals | `/administration/approvals` | `admin:approvals:view` | Not in menu, but route exists |
| Audit Trail | `/administration/audit-trail` | `admin:audit:view` | Not in menu, but route exists |

### My Drawer Section (Cashier)

| Menu Item | Route | Permission Code |
|-----------|-------|-----------------|
| My Drawer Summary | `/cashier/my-drawer` | `cashier:drawer:view` |
| Cash In | `/cashier/cash-in` | `cashier:cash:in` |
| Cash Out | `/cashier/cash-out` | `cashier:cash:out` |
| End-of-Day Submit | `/cashier/day-close` | `cashier:day-close:submit` |

## Recommended Role Permissions

### Cashier Role

Should have:
- `cashier:drawer:view` - View own drawer
- `cashier:cash:in` - Record cash in
- `cashier:cash:out` - Record cash out
- `cashier:day-close:submit` - Submit day close
- `operations:transaction:view` - View transaction form
- `operations:transaction:create` - Create transactions
- `operations:transaction-history:view` - View transaction history
- `operations:clients:view` - View clients
- `operations:clients:create` - Create clients

### Manager/Supervisor Role

Should have all Cashier permissions, plus:
- `operations:day:open` - Open day
- `operations:day:close` - Close day
- `operations:drawers:setup` - Drawer setup
- `operations:drawers:manage` - Drawer management
- `operations:drawers:approve` - Approve drawer closing
- `operations:cash-movements:view` - View cash movements
- `operations:cash-movements:create` - Create cash movements
- `finance:bank-accounts:view` - View bank accounts
- `finance:bank-accounts:manage` - Manage bank accounts
- `finance:bank-transactions:view` - View bank transactions
- `finance:bank-transactions:manage` - Manage bank transactions
- `reports:drawer:view` - View drawer reports
- `reports:currency-inventory:view` - View currency inventory reports
- `reports:day-close:view` - View day close reports
- `admin:approvals:view` - View approvals
- `admin:approvals:approve` - Approve requests
- `admin:audit:view` - View audit trail

### Super Admin Role

Should have ALL permissions (typically handled by `isSuperAdmin` flag, but can also be explicitly assigned).

## Troubleshooting

### Issue: Permissions not showing in frontend

1. **Check if permissions exist:**
   ```sql
   SELECT * FROM permissions WHERE code = 'operations:day:open';
   ```

2. **Check if permissions are assigned to user's role:**
   ```sql
   SELECT p.code, p.name
   FROM permissions p
   JOIN role_permissions rp ON p.id = rp.permission_id
   JOIN user_roles ur ON rp.role_id = ur.role_id
   WHERE ur.user_id = {your_user_id}
   AND p.code = 'operations:day:open';
   ```

3. **Check if user has the role:**
   ```sql
   SELECT r.name, u.name as user_name
   FROM users u
   JOIN user_roles ur ON u.id = ur.user_id
   JOIN roles r ON ur.role_id = r.id
   WHERE u.id = {your_user_id};
   ```

### Issue: Duplicate key errors

The migration scripts use `ON DUPLICATE KEY UPDATE`, so running them multiple times is safe. If you still get errors, check:

1. The `code` field in `permissions` table is UNIQUE
2. No conflicting permission codes exist

### Issue: Role IDs don't match

1. Query your actual role IDs:
   ```sql
   SELECT id, name FROM roles ORDER BY id;
   ```

2. Update the role IDs in `migration_assign_menu_permissions_to_roles.sql` before running it

## Integration with Menu Items Table

If you're using the `menu_items` table for dynamic menu generation, update it to reference the new permission codes:

```sql
-- Example: Update menu_items to reference new permissions
UPDATE menu_items 
SET permission_code = 'operations:drawers:setup'
WHERE route = '/operations/drawer-setup';

UPDATE menu_items 
SET permission_code = 'operations:drawers:manage'
WHERE route = '/operations/drawers';

UPDATE menu_items 
SET permission_code = 'operations:cash-movements:view'
WHERE route = '/operations/cash-movements';

UPDATE menu_items 
SET permission_code = 'cashier:drawer:view'
WHERE route = '/cashier/my-drawer';

UPDATE menu_items 
SET permission_code = 'cashier:cash:in'
WHERE route = '/cashier/cash-in';

UPDATE menu_items 
SET permission_code = 'cashier:cash:out'
WHERE route = '/cashier/cash-out';

UPDATE menu_items 
SET permission_code = 'cashier:day-close:submit'
WHERE route = '/cashier/day-close';
```

## Next Steps

After running the migrations:

1. ✅ Test menu visibility with different user roles
2. ✅ Verify that users can only see menus they have permissions for
3. ✅ Test that API endpoints properly check permissions
4. ✅ Update frontend navigation logic if needed
5. ✅ Document any custom role configurations

## Support

If you encounter issues:

1. Check the database logs for constraint violations
2. Verify the `permissions` table structure matches the expected schema
3. Ensure the `code` field is UNIQUE and properly indexed
4. Check that foreign key constraints are satisfied for `role_permissions` table

---

**Last Updated:** January 27, 2026  
**Version:** 1.0  
**Document Type:** Migration Guide
