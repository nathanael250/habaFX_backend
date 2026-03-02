# HabaFX Permissions & Access Control Documentation

This document outlines all routes, pages, and actions that need to be controlled by the role-based access control (RBAC) system. This will be used by the backend team to create the necessary database tables and permission management system.

## Permission Structure

Each permission should follow the pattern: `{module}:{resource}:{action}`

**Actions:**
- `view` - View/Read access
- `create` - Create new records
- `update` - Edit/Update existing records
- `delete` - Delete records
- `export` - Export data/reports
- `post` - Post/Approve transactions (for accounting entries)
- `approve` - Approve specific actions
- `manage` - Full management access (all CRUD operations)

---

## 1. MAIN MODULE

### 1.1 Dashboard
- **Route:** `/dashboard`
- **Permission:** `main:dashboard:view`
- **Actions:**
  - View dashboard statistics
  - View trading chart
  - View active exchange rates
  - View daily sales summary
  - View system status

---

## 2. OPERATIONS MODULE

### 2.1 Transaction (Buy/Sell Currency)
- **Route:** `/operations/transaction`
- **Permissions:**
  - `operations:transaction:view` - View transaction form
  - `operations:transaction:create` - Create buy/sell transactions
  - `operations:transaction:buy` - Create buy transactions only
  - `operations:transaction:sell` - Create sell transactions only
- **Actions:**
  - Create BUY transaction
  - Create SELL transaction
  - Create new client (inline)
  - Fetch exchange rates
  - Override exchange rates (if admin)

### 2.2 Transaction History
- **Route:** `/operations/transaction-history`
- **Permissions:**
  - `operations:transaction-history:view` - View transaction history
  - `operations:transaction-history:export` - Export transaction history
- **Actions:**
  - View all transactions
  - Filter transactions (by date, side, status)
  - Search transactions
  - Export report

### 2.3 Clients (KYC)
- **Route:** `/operations/clients`
- **Permissions:**
  - `operations:clients:view` - View clients list
  - `operations:clients:create` - Create new client
  - `operations:clients:update` - Edit client information
  - `operations:clients:delete` - Delete client
  - `operations:clients:manage` - Full client management
- **Actions:**
  - View clients list
  - Search clients
  - Create new client
  - Edit client details
  - Delete client
  - View client details

---

## 3. CURRENCY MANAGEMENT MODULE

### 3.1 Exchange Rates
- **Route:** `/currency/exchange-rates`
- **Permissions:**
  - `currency:exchange-rates:view` - View exchange rates
  - `currency:exchange-rates:create` - Create new exchange rate
  - `currency:exchange-rates:update` - Update exchange rate
  - `currency:exchange-rates:delete` - Delete exchange rate
  - `currency:exchange-rates:manage` - Full exchange rate management
- **Actions:**
  - View all exchange rates
  - Create new exchange rate
  - Edit exchange rate
  - Delete exchange rate
  - Activate/Deactivate exchange rate

### 3.2 Rate Configurations (Rate Policies)
- **Route:** `/currency/configurations`
- **Permissions:**
  - `currency:configurations:view` - View rate policies
  - `currency:configurations:create` - Create new rate policy
  - `currency:configurations:update` - Update rate policy
  - `currency:configurations:delete` - Delete rate policy
  - `currency:configurations:manage` - Full rate policy management
- **Actions:**
  - View rate policies
  - Create rate policy
  - Edit rate policy
  - Delete rate policy

### 3.3 Currency Inventory
- **Route:** `/currency/inventory`
- **Permissions:**
  - `currency:inventory:view` - View currency inventory
  - `currency:inventory:export` - Export inventory report
- **Actions:**
  - View currency inventory
  - View inventory summary
  - Export inventory report

---

## 4. FINANCE MODULE

### 4.1 Chart of Accounts
- **Route:** `/finance/chart-of-accounts`
- **Permissions:**
  - `finance:accounts:view` - View chart of accounts
  - `finance:accounts:create` - Create new account
  - `finance:accounts:update` - Update account
  - `finance:accounts:delete` - Delete account
  - `finance:accounts:manage` - Full account management
- **Actions:**
  - View account tree
  - Create new account
  - Edit account details
  - Delete account
  - View account details

### 4.2 General Ledger
- **Route:** `/finance/general-ledger`
- **Permissions:**
  - `finance:general-ledger:view` - View general ledger
  - `finance:general-ledger:export` - Export general ledger
- **Actions:**
  - View ledger entries
  - Filter by date range
  - Filter by account code
  - Filter by period
  - Filter by status
  - Search ledger entries
  - Export report

### 4.3 Accounts Receivable
- **Route:** `/finance/accounts-receivable`
- **Permissions:**
  - `finance:receivables:view` - View accounts receivable
  - `finance:receivables:create` - Create new receivable
  - `finance:receivables:update` - Update receivable
  - `finance:receivables:pay` - Record payment
  - `finance:receivables:manage` - Full receivables management
- **Actions:**
  - View receivables list
  - Create new receivable
  - View receivable details
  - Record payment
  - Search receivables

### 4.4 Accounts Payable
- **Route:** `/finance/accounts-payable`
- **Permissions:**
  - `finance:payables:view` - View accounts payable
  - `finance:payables:create` - Create new payable
  - `finance:payables:update` - Update payable
  - `finance:payables:pay` - Record payment
  - `finance:payables:manage` - Full payables management
- **Actions:**
  - View payables list
  - Create new payable
  - View payable details
  - Record payment
  - Search payables

### 4.5 Cash & Bank
- **Route:** `/finance/cash-bank`
- **Permissions:**
  - `finance:cash-bank:view` - View cash drawers and movements
  - `finance:cash-bank:open-drawer` - Open cash drawer
  - `finance:cash-bank:close-drawer` - Close cash drawer
  - `finance:cash-bank:create-movement` - Create cash movement
  - `finance:cash-bank:manage` - Full cash & bank management
- **Actions:**
  - View cash drawers
  - View cash movements
  - Open cash drawer
  - Close cash drawer
  - Create cash movement (FLOAT_IN, FLOAT_OUT, etc.)
  - View drawer details

### 4.6 Expenses
- **Route:** `/finance/expenses`
- **Permissions:**
  - `finance:expenses:view` - View expenses
  - `finance:expenses:create` - Create new expense
  - `finance:expenses:update` - Update expense
  - `finance:expenses:delete` - Delete expense
  - `finance:expenses:manage` - Full expense management
- **Actions:**
  - View expenses list
  - Create new expense
  - Edit expense
  - Delete expense
  - View expense details
  - Search expenses
  - Filter by date/status

### 4.7 Create Expense
- **Route:** `/finance/expenses/create`
- **Permissions:**
  - `finance:expenses:create` - Create new expense
  - `finance:expense-categories:create` - Create expense category (inline)
- **Actions:**
  - Create expense
  - Create expense category (inline form)

### 4.8 Manual Journal
- **Route:** `/finance/manual-journal`
- **Permissions:**
  - `finance:journal:view` - View journal entries
  - `finance:journal:create` - Create journal entry
  - `finance:journal:post` - Post journal entry
  - `finance:journal:save-draft` - Save as draft
  - `finance:journal:update` - Update journal entry
  - `finance:journal:delete` - Delete journal entry
  - `finance:journal:manage` - Full journal management
- **Actions:**
  - Create manual journal entry
  - Save as draft
  - Post journal entry
  - Edit journal entry
  - Delete journal entry
  - View journal entries

---

## 5. REPORTS MODULE

### 5.1 Daily Transactions Report
- **Route:** `/reports/daily-transactions`
- **Permissions:**
  - `reports:daily-transactions:view` - View daily transactions report
  - `reports:daily-transactions:export` - Export daily transactions report
- **Actions:**
  - View daily transactions
  - Filter by date
  - Filter by transaction type
  - Filter by currency
  - Export report

### 5.2 Profit & Loss Report
- **Route:** `/reports/profit-loss`
- **Permissions:**
  - `reports:profit-loss:view` - View profit & loss report
  - `reports:profit-loss:export` - Export profit & loss report
- **Actions:**
  - View profit & loss report
  - Filter by period
  - Filter by date range
  - Export report

### 5.3 Balance Sheet Report
- **Route:** `/reports/balance-sheet`
- **Permissions:**
  - `reports:balance-sheet:view` - View balance sheet report
  - `reports:balance-sheet:export` - Export balance sheet report
- **Actions:**
  - View balance sheet
  - Filter by date
  - Export report

### 5.4 Trial Balance Report
- **Route:** `/reports/trial-balance`
- **Permissions:**
  - `reports:trial-balance:view` - View trial balance report
  - `reports:trial-balance:export` - Export trial balance report
- **Actions:**
  - View trial balance
  - Filter by period
  - Filter by date
  - Export report

### 5.5 Cash Flow Report
- **Route:** `/reports/cash-flow`
- **Permissions:**
  - `reports:cash-flow:view` - View cash flow report
  - `reports:cash-flow:export` - Export cash flow report
- **Actions:**
  - View cash flow report
  - Filter by date range
  - Filter by period
  - Export report

---

## 6. ADMINISTRATION MODULE

### 6.1 User Management
- **Route:** `/administration/users`
- **Permissions:**
  - `administration:users:view` - View users list
  - `administration:users:create` - Create new user
  - `administration:users:update` - Update user
  - `administration:users:delete` - Delete user
  - `administration:users:manage` - Full user management
  - `administration:users:activate` - Activate/deactivate user
  - `administration:users:reset-password` - Reset user password
- **Actions:**
  - View users list
  - Create new user
  - Edit user details
  - Delete user
  - Activate/Deactivate user
  - Reset user password
  - Assign roles to user

### 6.2 Role Permissions
- **Route:** `/administration/roles`
- **Permissions:**
  - `administration:roles:view` - View roles and permissions
  - `administration:roles:create` - Create new role
  - `administration:roles:update` - Update role
  - `administration:roles:delete` - Delete role
  - `administration:roles:manage` - Full role management
  - `administration:roles:assign-permissions` - Assign permissions to role
- **Actions:**
  - View roles list
  - Create new role
  - Edit role
  - Delete role
  - Assign permissions to role
  - View role permissions

### 6.3 System Settings
- **Route:** `/administration/settings`
- **Permissions:**
  - `administration:settings:view` - View system settings
  - `administration:settings:update` - Update system settings
  - `administration:settings:manage` - Full settings management
- **Actions:**
  - View system settings
  - Update system settings
  - Configure system parameters

---

## 7. SPECIAL PERMISSIONS

### 7.1 Authentication
- **Permission:** `auth:login` - Access to login page
- **Permission:** `auth:logout` - Ability to logout

### 7.2 Currency Management (Special)
- **Permission:** `currency:rates:override` - Override exchange rates (admin only)
- **Permission:** `currency:rates:configure` - Configure rate policies (admin only)

### 7.3 Accounting Periods
- **Permission:** `finance:periods:lock` - Lock accounting periods
- **Permission:** `finance:periods:unlock` - Unlock accounting periods
- **Permission:** `finance:periods:view` - View accounting periods

---

## Database Schema Recommendations

### Suggested Tables:

1. **permissions** table
   - `id` (PK)
   - `code` (unique, e.g., "operations:transaction:create")
   - `name` (human-readable, e.g., "Create Transaction")
   - `module` (e.g., "operations")
   - `resource` (e.g., "transaction")
   - `action` (e.g., "create")
   - `description` (optional)
   - `created_at`
   - `updated_at`

2. **roles** table
   - `id` (PK)
   - `name` (unique, e.g., "Cashier", "Manager", "Admin")
   - `description` (optional)
   - `is_system` (boolean - system roles cannot be deleted)
   - `created_at`
   - `updated_at`

3. **role_permissions** table (many-to-many)
   - `id` (PK)
   - `role_id` (FK to roles)
   - `permission_id` (FK to permissions)
   - `created_at`

4. **user_roles** table (many-to-many)
   - `id` (PK)
   - `user_id` (FK to users)
   - `role_id` (FK to roles)
   - `created_at`

### Suggested Default Roles:

1. **Super Admin**
   - All permissions

2. **Admin**
   - All permissions except:
     - Cannot delete system roles
     - Cannot modify super admin users

3. **Manager**
   - View all reports
   - Export all reports
   - View all finance modules
   - Approve/post journal entries
   - Manage exchange rates
   - View users (read-only)

4. **Cashier**
   - Create transactions (buy/sell)
   - View transaction history
   - Create clients
   - View clients
   - Open/close cash drawers
   - Create cash movements
   - View own cash drawer

5. **Accountant**
   - All finance module permissions
   - View all reports
   - Export all reports
   - Create/edit journal entries
   - Post journal entries
   - Manage accounts receivable/payable

6. **Viewer/Read-Only**
   - View dashboard
   - View all reports (read-only)
   - View transaction history (read-only)
   - View clients (read-only)
   - View finance modules (read-only)

---

## API Endpoints for Permission Management

The backend should provide the following endpoints:

1. **GET** `/api/v1/permissions` - Get all permissions
2. **GET** `/api/v1/roles` - Get all roles
3. **GET** `/api/v1/roles/{id}` - Get role details with permissions
4. **POST** `/api/v1/roles` - Create new role
5. **PUT** `/api/v1/roles/{id}` - Update role
6. **DELETE** `/api/v1/roles/{id}` - Delete role
7. **POST** `/api/v1/roles/{id}/permissions` - Assign permissions to role
8. **DELETE** `/api/v1/roles/{id}/permissions/{permissionId}` - Remove permission from role
9. **GET** `/api/v1/users/{id}/permissions` - Get user's effective permissions
10. **GET** `/api/v1/users/{id}/roles` - Get user's roles

---

## Frontend Permission Check

The frontend should check permissions before:
1. Rendering navigation items
2. Showing action buttons
3. Allowing form submissions
4. Displaying data

**Example permission codes to check:**
- Navigation visibility: Check `{module}:{resource}:view`
- Create button: Check `{module}:{resource}:create`
- Edit button: Check `{module}:{resource}:update`
- Delete button: Check `{module}:{resource}:delete`
- Export button: Check `{module}:{resource}:export`

---

## Notes

1. All permissions follow a hierarchical structure: `module:resource:action`
2. The `manage` permission implies all CRUD operations (create, update, delete, view)
3. System roles (like Super Admin) should be protected from deletion
4. Users can have multiple roles, and permissions are additive (union of all role permissions)
5. Some actions may require multiple permissions (e.g., posting a journal entry requires both `create` and `post`)
6. Export permissions are separate from view permissions to allow read-only access without export capability

---

## Summary of Permission Count

- **Main Module:** 1 permission
- **Operations Module:** 9 permissions
- **Currency Management Module:** 9 permissions
- **Finance Module:** 25 permissions
- **Reports Module:** 10 permissions
- **Administration Module:** 12 permissions
- **Special Permissions:** 5 permissions

**Total: ~71 unique permissions**

This structure provides granular control over all features and actions in the HabaFX system.

