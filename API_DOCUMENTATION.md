# HABA Forex Bureau Management System - API Documentation

Complete API reference for all endpoints in the HABA Forex Bureau Management System.

## Base URL
All endpoints are prefixed with `/api/v1`

## Authentication
Most endpoints require JWT authentication. Include the token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

## Response Format
All endpoints return responses in the following format:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... }
}
```

---

## Table of Contents
1. [Authentication](#authentication)
2. [Users & Roles](#users--roles)
3. [Physical Drawers](#physical-drawers)
4. [Cash Drawers (Multi-Currency)](#cash-drawers-multi-currency)
5. [Day Closing](#day-closing)
5. [FX Transactions](#fx-transactions)
6. [Exchange Rates](#exchange-rates)
7. [Currencies](#currencies)
8. [Clients](#clients)
9. [Expenses](#expenses)
10. [Expense Categories](#expense-categories)
11. [Debtors & Creditors](#debtors--creditors)
12. [Journal Entries](#journal-entries)
13. [Journals](#journals)
14. [Accounts](#accounts)
15. [Accounting Periods](#accounting-periods)
16. [Bank Accounts](#bank-accounts)
17. [Bank Transactions](#bank-transactions)
18. [Rate Policies](#rate-policies)
19. [Cash Movements](#cash-movements)
20. [Reports](#reports)
21. [Dashboard](#dashboard)

---

## Authentication

### Login
**POST** `/api/v1/auth/login`

**Description:** Authenticate user and receive JWT token.

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzM4NCJ9...",
    "user": {
      "id": 1,
      "name": "John Doe",
      "email": "user@example.com",
      "isSuperAdmin": false,
      "isActive": true,
      "roles": [...],
      "permissions": ["operations:transaction:buy", ...]
    }
  }
}
```

---

## Users & Roles

### Get All Users
**GET** `/api/v1/users`

**Required Permission:** `admin:users:view`

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "isSuperAdmin": false,
      "isActive": true,
      "roles": [...],
      "createdAt": "2026-01-25T10:00:00",
      "updatedAt": "2026-01-25T10:00:00"
    }
  ]
}
```

### Get User by ID
**GET** `/api/v1/users/{id}`

**Required Permission:** `admin:users:view`

### Create User
**POST** `/api/v1/users`

**Required Permission:** `admin:users:create`

**Request Body:**
```json
{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "SecurePass123",
  "isSuperAdmin": false,
  "isActive": true,
  "roleIds": [2, 3]
}
```

### Update User
**PUT** `/api/v1/users/{id}`

**Required Permission:** `admin:users:update`

### Delete User
**DELETE** `/api/v1/users/{id}`

**Required Permission:** `admin:users:delete`

### Get Current User
**GET** `/api/v1/me`

**Description:** Get current authenticated user information with permissions.

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    "isSuperAdmin": false,
    "isActive": true,
    "roles": [...],
    "permissions": ["operations:transaction:buy", "operations:transaction:sell", ...]
  }
}
```

### Get User Roles
**GET** `/api/v1/users/{id}/roles`

**Required Permission:** `admin:users:view`

### Assign Roles to User
**POST** `/api/v1/users/{id}/roles`

**Required Permission:** `admin:users:update`

**Request Body:**
```json
{
  "roleIds": [2, 3, 4]
}
```

### Remove Role from User
**DELETE** `/api/v1/users/{userId}/roles/{roleId}`

**Required Permission:** `admin:users:update`

### Get All User Role Assignments
**GET** `/api/v1/user-role-assignments`

**Description:** Get all users with their role assignments.

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john@example.com",
      "roles": [...]
    }
  ]
}
```

### Get All Roles
**GET** `/api/v1/roles`

**Required Permission:** `admin:roles:view`

### Get Role by ID
**GET** `/api/v1/roles/{id}`

**Required Permission:** `admin:roles:view`

### Create Role
**POST** `/api/v1/roles`

**Required Permission:** `admin:roles:create`

**Request Body:**
```json
{
  "name": "Cashier",
  "description": "Cashier role",
  "isSystem": false,
  "isActive": true,
  "permissionIds": [1, 2, 3]
}
```

### Update Role
**PUT** `/api/v1/roles/{id}`

**Required Permission:** `admin:roles:update`

### Delete Role
**DELETE** `/api/v1/roles/{id}`

**Required Permission:** `admin:roles:delete`

### Get All Permissions
**GET** `/api/v1/permissions`

**Required Permission:** `admin:permissions:view`

### Get Permission by ID
**GET** `/api/v1/permissions/{id}`

**Required Permission:** `admin:permissions:view`

### Get Permission by Code
**GET** `/api/v1/permissions/code/{code}`

**Required Permission:** `admin:permissions:view`

---

## Physical Drawers

Physical drawer management endpoints for managing drawer hardware (code, name, location, etc.).

### Get All Drawers
**GET** `/api/v1/drawers`

**Required Permission:** `operations:drawers:view`

**Query Parameters:**
- `active` (optional): Filter by active status. If `true`, returns only active drawers.

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "code": "DRAWER-001",
      "name": "Main Counter Drawer",
      "location": "Counter 1",
      "description": "Primary drawer at main counter",
      "isActive": true,
      "createdAt": "2026-01-25T08:00:00",
      "updatedAt": "2026-01-25T08:00:00"
    },
    {
      "id": 2,
      "code": "DRAWER-002",
      "name": "Back Office Drawer",
      "location": "Back Office",
      "description": null,
      "isActive": true,
      "createdAt": "2026-01-25T08:00:00",
      "updatedAt": "2026-01-25T08:00:00"
    }
  ]
}
```

### Get Drawer by ID
**GET** `/api/v1/drawers/{id}`

**Required Permission:** `operations:drawers:view`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "code": "DRAWER-001",
    "name": "Main Counter Drawer",
    "location": "Counter 1",
    "description": "Primary drawer at main counter",
    "isActive": true,
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T08:00:00"
  }
}
```

### Get Drawer by Code
**GET** `/api/v1/drawers/code/{code}`

**Required Permission:** `operations:drawers:view`

**Example:** `/api/v1/drawers/code/DRAWER-001`

### Create Drawer
**POST** `/api/v1/drawers`

**Required Permission:** `operations:drawers:create`

**Request Body:**
```json
{
  "code": "DRAWER-001",
  "name": "Main Counter Drawer",
  "location": "Counter 1",
  "description": "Primary drawer at main counter",
  "isActive": true
}
```

**Response:**
```json
{
  "success": true,
  "message": "Drawer created successfully",
  "data": {
    "id": 1,
    "code": "DRAWER-001",
    "name": "Main Counter Drawer",
    "location": "Counter 1",
    "description": "Primary drawer at main counter",
    "isActive": true,
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T08:00:00"
  }
}
```

### Update Drawer
**PUT** `/api/v1/drawers/{id}`

**Required Permission:** `operations:drawers:update`

**Request Body:**
```json
{
  "code": "DRAWER-001",
  "name": "Main Counter Drawer - Updated",
  "location": "Counter 1 - Front",
  "description": "Updated description",
  "isActive": true
}
```

**Note:** All fields are optional. Only provided fields will be updated.

**Response:**
```json
{
  "success": true,
  "message": "Drawer updated successfully",
  "data": {
    "id": 1,
    "code": "DRAWER-001",
    "name": "Main Counter Drawer - Updated",
    "location": "Counter 1 - Front",
    "description": "Updated description",
    "isActive": true,
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T09:00:00"
  }
}
```

### Delete Drawer
**DELETE** `/api/v1/drawers/{id}`

**Required Permission:** `operations:drawers:delete`

**Description:** Deletes a drawer. Cannot delete if there are active cash drawer sessions using it.

**Response:**
```json
{
  "success": true,
  "message": "Drawer deleted successfully",
  "data": null
}
```

**Error Response (if drawer has active sessions):**
```json
{
  "success": false,
  "message": "Cannot delete drawer: 1 active cash drawer session(s) exist",
  "data": null
}
```

---

## Cash Drawers (Multi-Currency)

### Get Opening Suggestions
**GET** `/api/v1/cash-drawers/suggestions`

**Description:** Get suggested opening amounts based on vault balances, default floats, and previous day closing.

**Query Parameters:**
- `userId` (optional): User ID to open drawer for. Defaults to current user.
- `carryForwardEnabled` (optional, default: false): Use previous day's closing balance.

**Response:**
```json
{
  "success": true,
  "data": {
    "userId": 2,
    "userName": "John Cashier",
    "carryForwardEnabled": false,
    "suggestions": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "vaultBalance": 2000000.00,
        "defaultFloat": 500000.00,
        "suggestedOpening": 500000.00,
        "previousDayClosing": null
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "vaultBalance": 1000.00,
        "defaultFloat": 200.00,
        "suggestedOpening": 200.00,
        "previousDayClosing": null
      }
    ]
  }
}
```

### Open Drawer
**POST** `/api/v1/cash-drawers/open`

**Description:** Open a drawer with multiple currencies. Validates vault balances.

**Query Parameters:**
- `userId` (optional): User ID to open drawer for. Requires supervisor permission if different from current user.

**Request Body:**
```json
{
  "currencies": [
    {
      "currencyId": 1,
      "openingBalance": 500000
    },
    {
      "currencyId": 2,
      "openingBalance": 200
    },
    {
      "currencyId": 3,
      "openingBalance": 100
    }
  ]
}
```

**Response:**
```json
{
  "success": true,
  "message": "Drawer opened successfully",
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "OPEN",
    "openedAt": "2026-01-25T08:00:00",
    "closedAt": null,
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 500000.00,
        "closingBalance": null
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "openingBalance": 200.00,
        "currentBalance": 200.00,
        "closingBalance": null
      }
    ],
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T08:00:00"
  }
}
```

### Close Drawer
**POST** `/api/v1/cash-drawers/{id}/close`

**Description:** Close drawer with closing balances for each currency.

**Request Body:**
```json
{
  "1": 1200000.00,
  "2": 50.00,
  "3": 60.00
}
```
*(Map of currency ID to closing balance)*

**Response:**
```json
{
  "success": true,
  "message": "Drawer closed successfully",
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "CLOSED",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,
        "closingBalance": 1200000.00
      }
    ],
    "closedAt": "2026-01-25T18:00:00"
  }
}
```

### Get Drawer by ID
**GET** `/api/v1/cash-drawers/{id}`

### Get User Drawers
**GET** `/api/v1/cash-drawers/user/{userId}`

### Get All Open Drawers
**GET** `/api/v1/cash-drawers/open`

---

## Day Closing

### Get Day Status
**GET** `/api/v1/day-management/status`

**Description:** Get the status of the current day (today). Returns whether the day is open, closed, or locked, along with available actions.

**Response (Day is Open):**
```json
{
  "success": true,
  "data": {
    "date": "2026-01-25",
    "status": "OPEN",
    "message": "Day is open. No closing process has been started.",
    "canStartClosing": true,
    "canAddCounts": false,
    "canComplete": false,
    "canLock": false
  }
}
```

**Response (Day Closing in Progress):**
```json
{
  "success": true,
  "data": {
    "date": "2026-01-25",
    "status": "OPEN",
    "dayCloseId": 1,
    "closedBy": "Supervisor",
    "closedAt": null,
    "totalTransactions": 150,
    "totalBuyAmount": 5000000.00,
    "totalSellAmount": 6000000.00,
    "totalProfit": 1000000.00,
    "totalCashExpected": 2000000.00,
    "totalCashActual": 0.00,
    "totalVariance": null,
    "canStartClosing": false,
    "canAddCounts": true,
    "canComplete": true,
    "canLock": false,
    "message": "Day closing is in progress. Add drawer and currency counts."
  }
}
```

**Response (Day is Locked):**
```json
{
  "success": true,
  "data": {
    "date": "2026-01-25",
    "status": "LOCKED",
    "dayCloseId": 1,
    "closedBy": "Supervisor",
    "closedAt": "2026-01-25T18:00:00",
    "totalTransactions": 150,
    "totalBuyAmount": 5000000.00,
    "totalSellAmount": 6000000.00,
    "totalProfit": 1000000.00,
    "totalCashExpected": 2000000.00,
    "totalCashActual": 2000000.00,
    "totalVariance": 0.00,
    "canStartClosing": false,
    "canAddCounts": false,
    "canComplete": false,
    "canLock": false,
    "message": "Day closing is locked. No changes allowed."
  }
}
```

### Get Day Open Status
**GET** `/api/v1/day-management/open`

**Description:** Simplified endpoint to check if the day is open. Returns basic opening information.

**Response (Day is Open):**
```json
{
  "success": true,
  "data": {
    "date": "2026-01-26",
    "isOpen": true,
    "message": "Day is already open.",
    "openedAt": "2026-01-26T08:00:00",
    "openedBy": "John Cashier",
    "openedById": 2,
    "openingBalance": 700000.00,
    "openDrawersCount": 2
  }
}
```

**Response (Day is Not Open):**
```json
{
  "success": true,
  "data": {
    "date": "2026-01-26",
    "isOpen": false,
    "message": "Day is not open. No drawers have been opened today.",
    "openedAt": null,
    "openedBy": null,
    "openingBalance": 0.00
  }
}
```

### Get Day Status by Date
**GET** `/api/v1/day-management/status/{date}`

**Description:** Get the status of a specific date.

**Example:** `/api/v1/day-management/status/2026-01-25`

### Start Day Closing
**POST** `/api/v1/day-closings/start`

**Description:** Start the day closing process for a specific date. Calculates transaction totals, currency inventory, and drawer balances.

**Request Body:**
```json
{
  "closeDate": "2026-01-25"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Day closing started successfully",
  "data": {
    "id": 1,
    "closeDate": "2026-01-25",
    "status": "OPEN",
    "totalTransactions": 150,
    "totalBuyAmount": 5000000.00,
    "totalSellAmount": 6000000.00,
    "totalProfit": 1000000.00,
    "totalCashExpected": 2000000.00,
    "totalCashActual": 0.00,
    "currencyInventories": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 10000000.00,
        "bought": 5000000.00,
        "sold": 6000000.00,
        "systemClosing": 9000000.00,
        "actualClosing": null,
        "variance": null
      }
    ],
    "drawers": [
      {
        "drawerId": 15,
        "userId": 2,
        "userName": "John Cashier",
        "openingBalance": 500000.00,
        "systemBalance": 1200000.00,
        "physicalCount": null,
        "variance": null
      }
    ],
    "closedById": 1,
    "closedByName": "Supervisor",
    "closedAt": null
  }
}
```

### Add Drawer Count
**POST** `/api/v1/day-closings/{id}/drawer-count`

**Description:** Add physical cash count for a drawer.

**Request Body:**
```json
{
  "drawerId": 15,
  "physicalCount": 1200000.00,
  "notes": "Counted by supervisor"
}
```

### Add Currency Count
**POST** `/api/v1/day-closings/{id}/currency-count`

**Description:** Add physical currency count.

**Request Body:**
```json
{
  "currencyId": 1,
  "actualClosing": 9000000.00,
  "notes": "Physical count verified"
}
```

### Complete Day Closing
**POST** `/api/v1/day-closings/{id}/complete`

**Description:** Complete the day closing process. All drawers must be counted.

**Request Body:**
```json
{
  "notes": "Day closing completed successfully"
}
```

### Lock Day Closing
**POST** `/api/v1/day-closings/{id}/lock`

**Description:** Lock day closing to prevent further changes.

### Get Day Close by ID
**GET** `/api/v1/day-closings/{id}`

### Get Day Close by Date
**GET** `/api/v1/day-closings/date/{date}`

**Example:** `/api/v1/day-closings/date/2026-01-25`

### Get Day Closes by Date Range
**GET** `/api/v1/day-closings/date-range?startDate=2026-01-01&endDate=2026-01-31`

---

## FX Transactions

### Get All Transactions
**GET** `/api/v1/transactions`

**Required Permission:** `operations:transaction-history:view`

### Get Transaction by ID
**GET** `/api/v1/transactions/{id}`

**Required Permission:** `operations:transaction-history:view`

### Buy Currency
**POST** `/api/v1/transactions/buy`

**Required Permission:** `operations:transaction:buy`

**Request Body:**
```json
{
  "clientId": 1,
  "tradedCurrencyId": 2,
  "localCurrencyId": 1,
  "amountTraded": 100.00,
  "paidAmount": 120000.00,
  "dueDate": "2026-02-01"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Buy transaction created successfully",
  "data": {
    "id": 1,
    "transactionNumber": "TXN-2026-001",
    "cashierId": 2,
    "cashierName": "John Cashier",
    "clientId": 1,
    "clientName": "Jane Client",
    "side": "BUY",
    "tradedCurrencyId": 2,
    "tradedCurrencyCode": "USD",
    "localCurrencyId": 1,
    "localCurrencyCode": "RWF",
    "amountTraded": 100.00,
    "localAmount": 120000.00,
    "rateApplied": 1200.00,
    "paidAmount": 120000.00,
    "balanceAmount": 0.00,
    "dueDate": "2026-02-01",
    "status": "POSTED",
    "createdAt": "2026-01-25T10:00:00"
  }
}
```

### Sell Currency
**POST** `/api/v1/transactions/sell`

**Required Permission:** `operations:transaction:sell`

**Request Body:** Same as buy transaction

### Get Transactions by Cashier
**GET** `/api/v1/transactions/cashier/{cashierId}`

**Required Permission:** `operations:transaction-history:view`

### Get Transactions by Bank Account
**GET** `/api/v1/bank-transactions/bank-account/{bankAccountId}`

**Description:** Get all transactions for a specific bank account.

---

## Exchange Rates

### Get All Exchange Rates
**GET** `/api/v1/exchange-rates`

**Required Permission:** `currency:exchange-rates:view`

### Get Exchange Rate by ID
**GET** `/api/v1/exchange-rates/{id}`

**Required Permission:** `currency:exchange-rates:view`

### Get Active Rate for Currency
**GET** `/api/v1/exchange-rates/currency/{currencyId}/active`

**Description:** Get the currently active exchange rate for a specific currency.

**Required Permission:** `currency:exchange-rates:view`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 5,
    "currencyId": 2,
    "currencyCode": "USD",
    "baseRateType": "BUY",
    "buyRate": 1200.00,
    "sellRate": 1220.00,
    "calculationMode": "FIXED",
    "effectiveFrom": "2026-01-25T00:00:00",
    "effectiveTo": null,
    "isActive": true,
    "policyId": 1,
    "policyName": "Standard Policy",
    "createdById": 1,
    "createdByName": "Admin",
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T08:00:00"
  }
}
```

### Create Exchange Rate
**POST** `/api/v1/exchange-rates`

**Required Permission:** `currency:exchange-rates:create`

**Request Body:**
```json
{
  "currencyId": 2,
  "baseRateType": "BUY",
  "buyRate": 1200.00,
  "sellRate": 1220.00,
  "calculationMode": "FIXED",
  "effectiveFrom": "2026-01-25T00:00:00",
  "effectiveTo": null,
  "isActive": true,
  "policyId": 1
}
```

### Update Exchange Rate
**PUT** `/api/v1/exchange-rates/{id}`

**Required Permission:** `currency:exchange-rates:update`

**Request Body:** (Partial update - only include fields to update)
```json
{
  "buyRate": 1210.00,
  "sellRate": 1230.00,
  "isActive": true
}
```

### Delete Exchange Rate
**DELETE** `/api/v1/exchange-rates/{id}`

**Required Permission:** `currency:exchange-rates:delete`

---

## Currencies

### Get All Currencies
**GET** `/api/v1/currencies`

### Get Currency by ID
**GET** `/api/v1/currencies/{id}`

### Get Active Currencies
**GET** `/api/v1/currencies/active`

### Create Currency
**POST** `/api/v1/currencies`

**Request Body:**
```json
{
  "code": "EUR",
  "name": "Euro",
  "symbol": "€",
  "status": "ACTIVE"
}
```

### Update Currency
**PUT** `/api/v1/currencies/{id}`

### Delete Currency
**DELETE** `/api/v1/currencies/{id}`

---

## Clients

### Get All Clients
**GET** `/api/v1/clients`

**Required Permission:** `operations:clients:view`

### Get Client by ID
**GET** `/api/v1/clients/{id}`

**Required Permission:** `operations:clients:view`

### Create Client
**POST** `/api/v1/clients`

**Required Permission:** `operations:clients:create`

**Request Body:**
```json
{
  "fullName": "John Doe",
  "idType": "passport",
  "idNumber": "P123456",
  "phone": "+250788123456",
  "nationality": "Rwandan"
}
```

### Update Client
**PUT** `/api/v1/clients/{id}`

**Required Permission:** `operations:clients:update`

### Delete Client
**DELETE** `/api/v1/clients/{id}`

**Required Permission:** `operations:clients:delete`

---

## Expenses

### Get All Expenses
**GET** `/api/v1/expenses`

**Required Permission:** `operations:expenses:view`

### Get Expense by ID
**GET** `/api/v1/expenses/{id}`

**Required Permission:** `operations:expenses:view`

### Get Expenses by Date
**GET** `/api/v1/expenses/date/{date}`

**Example:** `/api/v1/expenses/date/2026-01-25`

**Required Permission:** `operations:expenses:view`

### Get Expenses by Date Range
**GET** `/api/v1/expenses/date-range?startDate=2026-01-01&endDate=2026-01-31`

**Required Permission:** `operations:expenses:view`

### Create Expense
**POST** `/api/v1/expenses`

**Required Permission:** `operations:expenses:create`

**Request Body:**
```json
{
  "categoryId": 1,
  "amount": 50000.00,
  "currencyId": 1,
  "description": "Office supplies",
  "expenseDate": "2026-01-25",
  "paymentMethod": "CASH",
  "drawerId": 15
}
```

### Update Expense
**PUT** `/api/v1/expenses/{id}`

**Required Permission:** `operations:expenses:update`

### Delete Expense
**DELETE** `/api/v1/expenses/{id}`

**Required Permission:** `operations:expenses:delete`

---

## Debtors & Creditors

### Get All Debtors
**GET** `/api/v1/debtors`

**Required Permission:** `finance:receivables:view`

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "clientName": "John Doe",
      "amount": 50000.00,
      "currencyId": 1,
      "currencyCode": "RWF",
      "reason": "Credit sale from FX transaction",
      "description": "Outstanding balance from FX transaction #123",
      "status": "UNPAID",
      "dueDate": "2026-02-01",
      "paidAmount": 0.00,
      "outstandingAmount": 50000.00,
      "createdById": 2,
      "createdByName": "Cashier Name",
      "createdAt": "2026-01-25T10:00:00",
      "updatedAt": "2026-01-25T10:00:00"
    }
  ]
}
```

### Get Debtor by ID
**GET** `/api/v1/debtors/{id}`

**Required Permission:** `finance:receivables:view`

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "clientName": "John Doe",
    "amount": 50000.00,
    "currencyId": 1,
    "currencyCode": "RWF",
    "reason": "Credit sale from FX transaction",
    "description": "Outstanding balance from FX transaction #123",
    "status": "UNPAID",
    "dueDate": "2026-02-01",
    "paidAmount": 0.00,
    "outstandingAmount": 50000.00,
    "createdById": 2,
    "createdByName": "Cashier Name",
    "createdAt": "2026-01-25T10:00:00",
    "updatedAt": "2026-01-25T10:00:00"
  }
}
```

### Create Debtor
**POST** `/api/v1/debtors`

**Required Permission:** `finance:receivables:create`

**Request Body:**
```json
{
  "clientName": "John Doe",
  "amount": 50000.00,
  "currencyId": 1,
  "reason": "Credit sale from FX transaction",
  "description": "Outstanding balance from FX transaction #123",
  "dueDate": "2026-02-01"
}
```

**Field Descriptions:**
- `clientName` (string, required): The name of the client who owes money. This is stored as text, not a reference to the clients table.
- `amount` (decimal, required): The total amount owed. Must be positive.
- `currencyId` (integer, required): The ID of the currency for this debt.
- `reason` (string, optional): Reason for the debt (e.g., "Credit sale from FX transaction").
- `description` (string, optional): Additional description/details.
- `dueDate` (date, optional): When the payment is due (format: YYYY-MM-DD).

**Response:**
```json
{
  "success": true,
  "message": "Debtor created successfully",
  "data": {
    "id": 1,
    "clientName": "John Doe",
    "amount": 50000.00,
    "currencyId": 1,
    "currencyCode": "RWF",
    "status": "UNPAID",
    "dueDate": "2026-02-01",
    "paidAmount": 0.00,
    "outstandingAmount": 50000.00
  }
}
```

### Delete Debtor
**DELETE** `/api/v1/debtors/{id}`

**Required Permission:** `finance:receivables:delete`

**Response:**
```json
{
  "success": true,
  "message": "Debtor deleted successfully",
  "data": null
}
```

### Get All Creditors
**GET** `/api/v1/creditors`

**Required Permission:** `operations:creditors:view`

### Get Creditor by ID
**GET** `/api/v1/creditors/{id}`

**Required Permission:** `operations:creditors:view`

### Create Creditor
**POST** `/api/v1/creditors`

**Required Permission:** `operations:creditors:create`

### Delete Creditor
**DELETE** `/api/v1/creditors/{id}`

**Required Permission:** `operations:creditors:delete`

---

## Journal Entries

### Get All Journal Entries
**GET** `/api/v1/journal-entries`

**Required Permission:** `accounting:journal-entries:view`

### Get Journal Entry by ID
**GET** `/api/v1/journal-entries/{id}`

**Required Permission:** `accounting:journal-entries:view`

### Create Manual Journal Entry
**POST** `/api/v1/journal-entries`

**Required Permission:** `accounting:journal-entries:create`

**Request Body:**
```json
{
  "entryDate": "2026-01-25",
  "period": "2026-01",
  "description": "Manual adjustment",
  "journalLines": [
    {
      "accountId": 1,
      "debit": 100000.00,
      "credit": 0.00,
      "currencyId": 1,
      "description": "Debit entry"
    },
    {
      "accountId": 2,
      "debit": 0.00,
      "credit": 100000.00,
      "currencyId": 1,
      "description": "Credit entry"
    }
  ]
}
```

### Get Journal Entries by Period
**GET** `/api/v1/journal-entries/period/{period}`

**Example:** `/api/v1/journal-entries/period/2026-01`

**Required Permission:** `accounting:journal-entries:view`

---

## Reports

### Get Daily Transaction Report
**GET** `/api/v1/reports/daily-transactions?date=2026-01-25`

**Required Permission:** `reports:view`

### Get Cash Drawer Report
**GET** `/api/v1/reports/cash-drawer/{drawerId}`

**Required Permission:** `reports:view`

### Get Profit & Loss Report
**GET** `/api/v1/reports/profit-loss?period=2026-01`

**Required Permission:** `reports:view`

### Get Trial Balance Report
**GET** `/api/v1/reports/trial-balance?period=2026-01`

**Required Permission:** `reports:view`

---

## Dashboard

### Get Dashboard Data
**GET** `/api/v1/dashboard`

**Description:** Get dashboard summary including daily transactions, open drawers, active rates, etc.

**Response:**
```json
{
  "success": true,
  "data": {
    "totalDailyTransactions": 150,
    "totalTransactionsCount": 5000,
    "dailySales": {
      "totalBuy": 5000000.00,
      "totalSell": 6000000.00,
      "buyCount": 75,
      "sellCount": 75
    },
    "openDrawersCount": 3,
    "activeRates": [
      {
        "currencyCode": "USD",
        "buyRate": 1200.00,
        "sellRate": 1220.00
      }
    ]
  }
}
```

---

## Cash Movements

### Get Cash Movement by ID
**GET** `/api/v1/cash-movements/{id}`

### Get Drawer Movements
**GET** `/api/v1/cash-movements/drawer/{drawerId}`

**Description:** Get all cash movements for a specific drawer.

### Create Cash Movement
**POST** `/api/v1/cash-movements`

**Request Body:**
```json
{
  "drawerId": 15,
  "currencyId": 1,
  "movementType": "FLOAT_IN",
  "amount": 100000.00,
  "referenceType": "MANUAL",
  "referenceId": null,
  "note": "Float addition"
}
```

**Note:** `currencyId` is required to specify which currency in the multi-currency drawer is affected.

**Movement Types:** `TRANSACTION`, `FLOAT_IN`, `FLOAT_OUT`, `ADJUSTMENT`, `TRANSFER_IN`, `TRANSFER_OUT`, `EXPENSE`, `AR`, `AP`

---

## Accounts

### Get All Accounts
**GET** `/api/v1/accounts`

**Required Permission:** `accounting:accounts:view`

### Get Account by ID
**GET** `/api/v1/accounts/{id}`

**Required Permission:** `accounting:accounts:view`

### Create Account
**POST** `/api/v1/accounts`

**Required Permission:** `accounting:accounts:create`

### Update Account
**PUT** `/api/v1/accounts/{id}`

**Required Permission:** `accounting:accounts:update`

---

## Accounting Periods

### Get All Accounting Periods
**GET** `/api/v1/accounting-periods`

### Lock Period
**POST** `/api/v1/accounting-periods/lock`

**Request Body:**
```json
{
  "period": "2026-01"
}
```

---

## Journals

### Get All Journals
**GET** `/api/v1/journals`

**Description:** Get all journals in the system.

### Get Active Journals
**GET** `/api/v1/journals/active`

**Description:** Get all active journals.

### Get Journal by Code
**GET** `/api/v1/journals/code/{code}`

**Description:** Get a journal by its code.

---

## Bank Accounts

### Get All Bank Accounts
**GET** `/api/v1/bank-accounts`

### Get Bank Account by ID
**GET** `/api/v1/bank-accounts/{id}`

### Get Active Bank Accounts
**GET** `/api/v1/bank-accounts/active`

### Create Bank Account
**POST** `/api/v1/bank-accounts`

**Request Body:**
```json
{
  "bankName": "Bank of Rwanda",
  "accountNumber": "1234567890",
  "accountName": "HABA Forex Bureau",
  "accountType": "CURRENT",
  "currencyId": 1,
  "status": "ACTIVE"
}
```

---

## Bank Transactions

### Get All Bank Transactions
**GET** `/api/v1/bank-transactions`

### Get Bank Transaction by ID
**GET** `/api/v1/bank-transactions/{id}`

### Create Bank Transaction
**POST** `/api/v1/bank-transactions`

**Request Body:**
```json
{
  "bankAccountId": 1,
  "transactionType": "DEPOSIT",
  "amount": 1000000.00,
  "currencyId": 1,
  "transactionDate": "2026-01-25",
  "reference": "REF-001",
  "description": "Daily deposit"
}
```

**Transaction Types:** `DEPOSIT`, `WITHDRAWAL`, `TRANSFER_IN`, `TRANSFER_OUT`, `FEE`, `INTEREST`

---

## Rate Policies

### Get All Rate Policies
**GET** `/api/v1/rate-policies`

**Required Permission:** `currency:rate-policies:view`

### Get Rate Policy by ID
**GET** `/api/v1/rate-policies/{id}`

**Required Permission:** `currency:rate-policies:view`

### Create Rate Policy
**POST** `/api/v1/rate-policies`

**Required Permission:** `currency:rate-policies:create`

**Request Body:**
```json
{
  "name": "Standard Policy",
  "description": "Standard rate calculation policy",
  "spreadType": "FIXED",
  "spreadValue": 20.00,
  "status": "ACTIVE"
}
```

### Update Rate Policy
**PUT** `/api/v1/rate-policies/{id}`

**Required Permission:** `currency:rate-policies:update`

### Delete Rate Policy
**DELETE** `/api/v1/rate-policies/{id}`

**Required Permission:** `currency:rate-policies:delete`

---

## Expense Categories

### Get All Expense Categories
**GET** `/api/v1/expense-categories`

**Required Permission:** `operations:expense-categories:view`

### Get Expense Category by ID
**GET** `/api/v1/expense-categories/{id}`

**Required Permission:** `operations:expense-categories:view`

### Get Active Expense Categories
**GET** `/api/v1/expense-categories/active`

**Required Permission:** `operations:expense-categories:view`

### Create Expense Category
**POST** `/api/v1/expense-categories`

**Required Permission:** `operations:expense-categories:create`

**Request Body:**
```json
{
  "name": "Office Supplies",
  "description": "Office supplies and stationery",
  "isActive": true
}
```

### Update Expense Category
**PUT** `/api/v1/expense-categories/{id}`

**Required Permission:** `operations:expense-categories:update`

### Delete Expense Category
**DELETE** `/api/v1/expense-categories/{id}`

**Required Permission:** `operations:expense-categories:delete`

---

## Error Responses

All endpoints may return error responses in the following format:

```json
{
  "success": false,
  "message": "Error message here",
  "data": null
}
```

### Common HTTP Status Codes
- `200 OK` - Success
- `201 Created` - Resource created successfully
- `400 Bad Request` - Validation error
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Permission Codes Reference

### Admin Permissions
- `admin:users:view`, `admin:users:create`, `admin:users:update`, `admin:users:delete`
- `admin:roles:view`, `admin:roles:create`, `admin:roles:update`, `admin:roles:delete`
- `admin:permissions:view`

### Operations Permissions
- `operations:transaction:buy`, `operations:transaction:sell`
- `operations:transaction-history:view`
- `operations:clients:view`, `operations:clients:create`, `operations:clients:update`, `operations:clients:delete`
- `operations:expenses:view`, `operations:expenses:create`, `operations:expenses:update`, `operations:expenses:delete`
- `operations:expense-categories:view`, `operations:expense-categories:create`, `operations:expense-categories:update`, `operations:expense-categories:delete`
- `operations:debtors:view`, `operations:debtors:create`, `operations:debtors:delete`
- `operations:creditors:view`, `operations:creditors:create`, `operations:creditors:delete`
- `operations:drawers:open`

### Currency Permissions
- `currency:exchange-rates:view`, `currency:exchange-rates:create`, `currency:exchange-rates:update`, `currency:exchange-rates:delete`
- `currency:rate-policies:view`, `currency:rate-policies:create`, `currency:rate-policies:update`, `currency:rate-policies:delete`

### Accounting Permissions
- `accounting:accounts:view`, `accounting:accounts:create`, `accounting:accounts:update`
- `accounting:journal-entries:view`, `accounting:journal-entries:create`

### Reports Permissions
- `reports:view`

---

## Notes

1. **Multi-Currency Drawers**: All drawer operations now support multiple currencies per drawer. Opening and closing require currency-specific balances.

2. **Vault Balance Validation**: When opening drawers, the system validates that opening amounts don't exceed available vault balances.

3. **Day Closing Workflow**: 
   - Start day closing → Add drawer counts → Add currency counts → Complete → Lock

4. **Active Exchange Rates**: Use `/api/v1/exchange-rates/currency/{currencyId}/active` to get the currently active rate for a currency.

5. **Permission Checks**: Most endpoints require specific permissions. Super admins bypass all permission checks.

---

**Last Updated:** January 2026  
**Version:** 2.0
