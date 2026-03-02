# Cash Drawer API Usage Guide - Version 2.1

Complete guide for using the Cash Drawer Management APIs in the HABA Forex Bureau Management System.

**Version:** 2.1 (Production-Ready)  
**Last Updated:** January 2026

## Table of Contents
1. [Overview](#overview)
2. [Base URL](#base-url)
3. [Authentication](#authentication)
4. [API Endpoints](#api-endpoints)
5. [Workflows](#workflows)
6. [Request/Response Examples](#requestresponse-examples)
7. [Error Handling](#error-handling)
8. [Best Practices](#best-practices)
9. [Security & Permissions](#security--permissions)
10. [Vault Balance Source](#vault-balance-source)

---

## Overview

The Cash Drawer Management system supports **multi-currency drawers**, allowing each cashier to handle multiple currencies in a single drawer session. This guide covers all endpoints for managing drawer operations including approval workflows, adjustments, and transfers.

### Key Concepts

- **Drawer Session**: Represents a cashier's daily cash responsibility (`cash_drawers` table)
- **Multi-Currency Support**: Each drawer can hold multiple currencies (`cash_drawer_currencies` table)
- **Opening Balance**: Initial cash amount per currency when drawer opens
- **Current Balance**: Running balance that updates with transactions
- **Closing Balance**: Physical count when drawer closes
- **Variance**: Difference between current balance (system) and closing balance (physical count)
- **Business Date**: The business day the drawer belongs to (links to day closing)

### Important Rules

1. **One Open Drawer Per Cashier**: A cashier can only have one open drawer at a time
2. **Vault Validation**: Opening balances cannot exceed available vault balances
3. **Transaction Requirement**: FX transactions require an open drawer for the local currency
4. **Day Closing**: All drawers must be closed before day closing can complete
5. **Approval Workflow**: Drawer closing requires supervisor approval if variance exists
6. **Business Date**: Each drawer is tied to a specific business date for day closing

### Drawer Status Flow

```
OPEN → PENDING_APPROVAL → CLOSED
  ↓           ↓
  └──────────┘
  (if rejected, back to OPEN)
```

---

## Base URL

All endpoints are prefixed with:
```
/api/v1/cash-drawers
```

---

## Authentication

All endpoints require JWT authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your-jwt-token>
```

---

## API Endpoints

### 1. Get Opening Suggestions

**GET** `/api/v1/cash-drawers/suggestions`

Get suggested opening amounts based on vault balances, default floats, and previous day closing.

**Query Parameters:**
- `userId` (optional): User ID to get suggestions for. Defaults to current user.
- `carryForwardEnabled` (optional, default: `false`): Use previous day's closing balance.

**Required Permission:** None (cashier can view their own suggestions)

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
        "currencyName": "Rwandan Franc",
        "vaultBalance": 2000000.00,
        "defaultFloat": 500000.00,
        "previousDayClosing": null,
        "suggestedOpening": 500000.00
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "currencyName": "US Dollar",
        "vaultBalance": 1000.00,
        "defaultFloat": 200.00,
        "previousDayClosing": null,
        "suggestedOpening": 200.00
      }
    ]
  }
}
```

**Use Case:** Display suggested opening amounts to supervisor before opening drawer.

---

### 2. Open Drawer

**POST** `/api/v1/cash-drawers/open`

Open a drawer with multiple currencies. Validates vault balances before opening.

**Query Parameters:**
- `userId` (optional): User ID to open drawer for. Requires supervisor permission if different from current user.

**Request Body:**
```json
{
  "currencies": [
    {
      "currencyId": 1,
      "openingBalance": 500000.00
    },
    {
      "currencyId": 2,
      "openingBalance": 200.00
    },
    {
      "currencyId": 3,
      "openingBalance": 100.00
    }
  ]
}
```

**Validation Rules:**
- At least one currency is required
- Opening balance cannot be negative
- Opening balance cannot exceed vault balance
- User cannot have another open drawer

**Required Permission:** 
- Cashier: Can open own drawer
- Supervisor: `operations:drawers:open` to open for others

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
    "businessDate": "2026-01-26",
    "openedAt": "2026-01-26T08:00:00",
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
    "createdAt": "2026-01-26T08:00:00",
    "updatedAt": "2026-01-26T08:00:00"
  }
}
```

**Note:** `businessDate` is automatically set to the current date when drawer opens.

---

### 3. Get My Open Drawer

**GET** `/api/v1/cash-drawers/me/open`

Get the current user's open drawer. Returns 404 if no open drawer exists.

**Required Permission:** None (cashier can only see their own)

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "OPEN",
    "businessDate": "2026-01-26",
    "openedAt": "2026-01-26T08:00:00",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 750000.00,
        "closingBalance": null
      }
    ]
  }
}
```

**Error Response (No Open Drawer):**
```json
{
  "success": false,
  "message": "No open drawer found for current user",
  "data": null
}
```

**Use Case:** Cashier UI to display current drawer status without needing drawer ID.

---

### 4. Submit Drawer for Closing (Cashier)

**POST** `/api/v1/cash-drawers/{id}/submit-close`

Cashier submits drawer closing with physical counts. Drawer status changes to `PENDING_APPROVAL`.

**Path Parameters:**
- `id`: Drawer ID

**Request Body:**
```json
{
  "currencies": [
    {
      "currencyId": 1,
      "closingBalance": 1200000.00
    },
    {
      "currencyId": 2,
      "closingBalance": 50.00
    },
    {
      "currencyId": 3,
      "closingBalance": 60.00
    }
  ],
  "note": "End of day count - all currencies verified"
}
```

**Validation Rules:**
- Only drawer owner can submit
- Drawer must be OPEN
- All currencies in drawer should have closing balances
- Closing balance cannot be negative

**Required Permission:** None (cashier can submit their own drawer)

**Response:**
```json
{
  "success": true,
  "message": "Drawer submitted for approval",
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "PENDING_APPROVAL",
    "businessDate": "2026-01-26",
    "openedAt": "2026-01-26T08:00:00",
    "closedAt": null,
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,
        "closingBalance": 1200000.00,
        "expectedBalance": 1200000.00,
        "variance": 0.00,
        "varianceStatus": "OK"
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "openingBalance": 200.00,
        "currentBalance": 50.00,
        "closingBalance": 50.00,
        "expectedBalance": 50.00,
        "variance": 0.00,
        "varianceStatus": "OK"
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "openingBalance": 100.00,
        "currentBalance": 60.00,
        "closingBalance": 60.00,
        "expectedBalance": 60.00,
        "variance": 0.00,
        "varianceStatus": "OK"
      }
    ],
    "submittedAt": "2026-01-26T18:00:00",
    "submittedBy": "John Cashier",
    "note": "End of day count - all currencies verified"
  }
}
```

**Variance Calculation:**
- `expectedBalance` = `currentBalance` (system calculated)
- `variance` = `closingBalance` - `expectedBalance`
- `varianceStatus` = "OK" if variance = 0, "SHORT" if negative, "OVER" if positive

---

### 5. Approve Drawer Closing (Supervisor)

**POST** `/api/v1/cash-drawers/{id}/approve-close`

Supervisor approves drawer closing. Drawer status changes to `CLOSED`.

**Path Parameters:**
- `id`: Drawer ID

**Request Body:**
```json
{
  "note": "Approved - all variances within acceptable limits"
}
```

**Validation Rules:**
- Drawer must be in `PENDING_APPROVAL` status
- Requires supervisor permission

**Required Permission:** `operations:drawers:approve`

**Response:**
```json
{
  "success": true,
  "message": "Drawer closing approved",
  "data": {
    "id": 15,
    "status": "CLOSED",
    "closedAt": "2026-01-26T18:15:00",
    "approvedBy": "Supervisor Name",
    "approvedAt": "2026-01-26T18:15:00",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,
        "closingBalance": 1200000.00,
        "expectedBalance": 1200000.00,
        "variance": 0.00,
        "varianceStatus": "OK"
      }
    ]
  }
}
```

---

### 6. Reject Drawer Closing (Supervisor)

**POST** `/api/v1/cash-drawers/{id}/reject-close`

Supervisor rejects drawer closing. Drawer status returns to `OPEN` for recount.

**Path Parameters:**
- `id`: Drawer ID

**Request Body:**
```json
{
  "reason": "Variance too large - please recount USD",
  "note": "USD variance of -50.00 exceeds acceptable limit"
}
```

**Validation Rules:**
- Drawer must be in `PENDING_APPROVAL` status
- Requires supervisor permission
- Reason is required

**Required Permission:** `operations:drawers:approve`

**Response:**
```json
{
  "success": true,
  "message": "Drawer closing rejected",
  "data": {
    "id": 15,
    "status": "OPEN",
    "rejectedBy": "Supervisor Name",
    "rejectedAt": "2026-01-26T18:20:00",
    "rejectionReason": "Variance too large - please recount USD"
  }
}
```

**Note:** When rejected, closing balances are cleared and drawer returns to OPEN status.

---

### 7. Close Drawer (Direct - No Approval)

**POST** `/api/v1/cash-drawers/{id}/close`

Close drawer directly without approval workflow. Use this for systems without approval requirement.

**Path Parameters:**
- `id`: Drawer ID

**Request Body:**
```json
{
  "currencies": [
    {
      "currencyId": 1,
      "closingBalance": 1200000.00
    },
    {
      "currencyId": 2,
      "closingBalance": 50.00
    }
  ],
  "note": "End of day count"
}
```

**Response:** Same as submit-close, but status goes directly to `CLOSED`.

---

### 8. Adjust Drawer Balance

**POST** `/api/v1/cash-drawers/{id}/adjust`

Make manual adjustment to drawer balance (for errors, corrections, etc.).

**Path Parameters:**
- `id`: Drawer ID

**Request Body:**
```json
{
  "currencyId": 1,
  "amount": 50000.00,
  "reason": "CORRECTION",
  "reference": "ADJ-001",
  "note": "Correction for miscounted transaction"
}
```

**Validation Rules:**
- Drawer must be OPEN
- Amount can be positive (increase) or negative (decrease)
- Reason is required
- Requires supervisor permission

**Required Permission:** `operations:drawers:adjust`

**Response:**
```json
{
  "success": true,
  "message": "Drawer balance adjusted successfully",
  "data": {
    "id": 15,
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 800000.00,
        "closingBalance": null
      }
    ],
    "adjustment": {
      "currencyId": 1,
      "amount": 50000.00,
      "reason": "CORRECTION",
      "reference": "ADJ-001",
      "adjustedAt": "2026-01-26T14:30:00",
      "adjustedBy": "Supervisor Name"
    }
  }
}
```

**What Happens:**
- Updates `currentBalance` in `cash_drawer_currencies`
- Creates `cash_movements` record (type: `ADJUSTMENT`)
- Creates journal entry for variance account (if configured)

**Adjustment Reasons:**
- `CORRECTION` - Fix counting error
- `SHORTAGE` - Record cash shortage
- `OVERAGE` - Record cash overage
- `VOID` - Void previous transaction
- `OTHER` - Other reason (specify in note)

---

### 9. Transfer Between Drawers/Vault

**POST** `/api/v1/cash-drawers/transfer`

Transfer cash between drawers or between drawer and vault.

**Request Body:**
```json
{
  "fromDrawerId": 15,
  "toDrawerId": 16,
  "currencyId": 1,
  "amount": 100000.00,
  "note": "Transfer to backup drawer"
}
```

**For Vault Transfers:**
```json
{
  "fromDrawerId": 15,
  "toDrawerId": null,
  "toVault": true,
  "currencyId": 1,
  "amount": 200000.00,
  "note": "Return excess to vault"
}
```

**Validation Rules:**
- Both drawers must be OPEN (if transferring between drawers)
- Source drawer must have sufficient balance
- Amount must be positive
- Requires supervisor permission

**Required Permission:** `operations:drawers:transfer`

**Response:**
```json
{
  "success": true,
  "message": "Transfer completed successfully",
  "data": {
    "transferId": 1,
    "fromDrawerId": 15,
    "toDrawerId": 16,
    "currencyId": 1,
    "currencyCode": "RWF",
    "amount": 100000.00,
    "transferredAt": "2026-01-26T15:00:00",
    "transferredBy": "Supervisor Name",
    "note": "Transfer to backup drawer"
  }
}
```

**What Happens:**
- Decreases `currentBalance` in source drawer currency
- Increases `currentBalance` in destination drawer currency (or vault)
- Creates `cash_movements` records:
  - Source: `TRANSFER_OUT`
  - Destination: `TRANSFER_IN`
- Creates journal entries for accounting

---

### 10. Get Drawer by ID

**GET** `/api/v1/cash-drawers/{id}`

Get detailed information about a specific drawer.

**Path Parameters:**
- `id`: Drawer ID

**Required Permission:** 
- Cashier: Can view own drawer
- Supervisor: `operations:drawers:view` to view any drawer

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "OPEN",
    "businessDate": "2026-01-26",
    "openedAt": "2026-01-26T08:00:00",
    "closedAt": null,
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 750000.00,
        "closingBalance": null,
        "expectedBalance": null,
        "variance": null,
        "varianceStatus": null
      }
    ],
    "createdAt": "2026-01-26T08:00:00",
    "updatedAt": "2026-01-26T10:30:00"
  }
}
```

---

### 11. Get User Drawers

**GET** `/api/v1/cash-drawers/user/{userId}`

Get all drawer sessions for a specific user (history).

**Path Parameters:**
- `userId`: User ID

**Required Permission:**
- Cashier: Can only view own history
- Supervisor: `operations:drawers:view` to view any user's history

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 15,
      "userId": 2,
      "userName": "John Cashier",
      "status": "CLOSED",
      "businessDate": "2026-01-26",
      "openedAt": "2026-01-26T08:00:00",
      "closedAt": "2026-01-26T18:00:00",
      "currencies": [...]
    }
  ]
}
```

---

### 12. Get All Open Drawers

**GET** `/api/v1/cash-drawers/open`

Get all currently open drawers in the system.

**Required Permission:** `operations:drawers:view` (supervisor only)

**Response:**
```json
{
  "success": true,
  "data": [
    {
      "id": 15,
      "userId": 2,
      "userName": "John Cashier",
      "status": "OPEN",
      "businessDate": "2026-01-26",
      "openedAt": "2026-01-26T08:00:00",
      "currencies": [...]
    }
  ]
}
```

**Use Case:** Supervisor dashboard to see all active drawers.

---

## Workflows

### Workflow 1: Opening a Drawer (Supervisor)

1. **Get Opening Suggestions**
   ```
   GET /api/v1/cash-drawers/suggestions?userId=2
   ```

2. **Review Suggestions**
   - Check vault balances
   - Review default floats
   - Adjust if needed

3. **Open Drawer**
   ```
   POST /api/v1/cash-drawers/open?userId=2
   Body: { "currencies": [...] }
   ```

4. **Verify Drawer Opened**
   ```
   GET /api/v1/cash-drawers/{drawerId}
   ```

### Workflow 2: Opening a Drawer (Cashier Self-Service)

1. **Get Suggestions for Self**
   ```
   GET /api/v1/cash-drawers/suggestions
   ```

2. **Open Own Drawer**
   ```
   POST /api/v1/cash-drawers/open
   Body: { "currencies": [...] }
   ```

### Workflow 3: Closing a Drawer (With Approval)

1. **Get Current Drawer**
   ```
   GET /api/v1/cash-drawers/me/open
   ```

2. **Count Physical Cash**
   - Count each currency
   - Record amounts

3. **Submit for Closing**
   ```
   POST /api/v1/cash-drawers/{drawerId}/submit-close
   Body: {
     "currencies": [
       { "currencyId": 1, "closingBalance": 1200000.00 },
       { "currencyId": 2, "closingBalance": 50.00 }
     ],
     "note": "End of day count"
   }
   ```

4. **Supervisor Reviews**
   - Check variances
   - Review notes

5. **Supervisor Approves or Rejects**
   ```
   POST /api/v1/cash-drawers/{drawerId}/approve-close
   OR
   POST /api/v1/cash-drawers/{drawerId}/reject-close
   ```

### Workflow 4: Making an Adjustment

1. **Identify Issue**
   - Counting error
   - Transaction error
   - Other discrepancy

2. **Get Drawer Details**
   ```
   GET /api/v1/cash-drawers/{drawerId}
   ```

3. **Make Adjustment**
   ```
   POST /api/v1/cash-drawers/{drawerId}/adjust
   Body: {
     "currencyId": 1,
     "amount": 50000.00,
     "reason": "CORRECTION",
     "note": "Fix counting error"
   }
   ```

### Workflow 5: Transfer Between Drawers

1. **Identify Need**
   - Excess cash in one drawer
   - Shortage in another drawer
   - Return to vault

2. **Execute Transfer**
   ```
   POST /api/v1/cash-drawers/transfer
   Body: {
     "fromDrawerId": 15,
     "toDrawerId": 16,
     "currencyId": 1,
     "amount": 100000.00,
     "note": "Transfer excess"
   }
   ```

---

## Request/Response Examples

### Example 1: Opening Drawer with Multiple Currencies

**Request:**
```bash
curl -X POST "http://localhost:8080/api/v1/cash-drawers/open" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "currencies": [
      {
        "currencyId": 1,
        "openingBalance": 500000.00
      },
      {
        "currencyId": 2,
        "openingBalance": 200.00
      }
    ]
  }'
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
    "businessDate": "2026-01-26",
    "openedAt": "2026-01-26T08:00:00",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 500000.00,
        "closingBalance": null
      }
    ]
  }
}
```

### Example 2: Submitting Drawer for Closing

**Request:**
```bash
curl -X POST "http://localhost:8080/api/v1/cash-drawers/15/submit-close" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "currencies": [
      {
        "currencyId": 1,
        "closingBalance": 1200000.00
      },
      {
        "currencyId": 2,
        "closingBalance": 50.00
      }
    ],
    "note": "End of day count - verified"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Drawer submitted for approval",
  "data": {
    "id": 15,
    "status": "PENDING_APPROVAL",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,
        "closingBalance": 1200000.00,
        "expectedBalance": 1200000.00,
        "variance": 0.00,
        "varianceStatus": "OK"
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "openingBalance": 200.00,
        "currentBalance": 50.00,
        "closingBalance": 45.00,
        "expectedBalance": 50.00,
        "variance": -5.00,
        "varianceStatus": "SHORT"
      }
    ],
    "submittedAt": "2026-01-26T18:00:00"
  }
}
```

### Example 3: Making an Adjustment

**Request:**
```bash
curl -X POST "http://localhost:8080/api/v1/cash-drawers/15/adjust" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "currencyId": 1,
    "amount": 50000.00,
    "reason": "CORRECTION",
    "reference": "ADJ-001",
    "note": "Correction for miscounted transaction"
  }'
```

---

## Error Handling

### Common Error Responses

**401 Unauthorized:**
```json
{
  "success": false,
  "message": "User not authenticated",
  "data": null
}
```

**403 Forbidden:**
```json
{
  "success": false,
  "message": "You do not have permission to perform this action: operations:drawers:approve",
  "data": null
}
```

**404 Not Found:**
```json
{
  "success": false,
  "message": "CashDrawer with id 999 not found",
  "data": null
}
```

**400 Bad Request (Validation Error):**
```json
{
  "success": false,
  "message": "At least one currency is required",
  "data": null
}
```

**400 Bad Request (Business Logic Error):**
```json
{
  "success": false,
  "message": "You already have an open drawer",
  "data": null
}
```

**400 Bad Request (Insufficient Balance):**
```json
{
  "success": false,
  "message": "Insufficient balance in drawer. Current: 50000.00, Required: 100000.00",
  "data": null
}
```

---

## Best Practices

### 1. Opening Drawers

- ✅ Always get suggestions first to show vault balances
- ✅ Validate opening amounts don't exceed vault
- ✅ Open drawer with all required currencies at once
- ✅ Verify drawer opened successfully before proceeding
- ✅ Set business date correctly (usually current date)
- ❌ Don't open drawer without checking vault balance
- ❌ Don't open multiple drawers for same user

### 2. Closing Drawers

- ✅ Count physical cash carefully
- ✅ Record closing balance for all currencies
- ✅ Submit for approval if variance exists
- ✅ Include notes explaining any variances
- ✅ Verify closure before leaving
- ❌ Don't close drawer without physical count
- ❌ Don't close another user's drawer
- ❌ Don't skip approval if required by policy

### 3. Adjustments

- ✅ Always provide clear reason
- ✅ Document in note field
- ✅ Use reference number for tracking
- ✅ Get supervisor approval before adjusting
- ❌ Don't adjust without proper authorization
- ❌ Don't adjust without documenting reason

### 4. Transfers

- ✅ Verify both drawers are open
- ✅ Check balances before transferring
- ✅ Document reason in note
- ✅ Get supervisor approval
- ❌ Don't transfer without authorization
- ❌ Don't transfer more than available

### 5. Monitoring

- ✅ Check drawer status before transactions
- ✅ Monitor current balances during day
- ✅ Review drawer history regularly
- ✅ Track variances (closing vs current balance)
- ✅ Review pending approvals daily

---

## Security & Permissions

### Permission Matrix

| Action | Cashier | Supervisor |
|--------|---------|------------|
| View own drawer | ✅ | ✅ |
| View all drawers | ❌ | ✅ (`operations:drawers:view`) |
| Open own drawer | ✅ | ✅ |
| Open drawer for others | ❌ | ✅ (`operations:drawers:open`) |
| Submit own drawer for close | ✅ | ✅ |
| Approve drawer closing | ❌ | ✅ (`operations:drawers:approve`) |
| Reject drawer closing | ❌ | ✅ (`operations:drawers:approve`) |
| Adjust drawer | ❌ | ✅ (`operations:drawers:adjust`) |
| Transfer between drawers | ❌ | ✅ (`operations:drawers:transfer`) |

### Security Rules

1. **Cashier Access:**
   - Can only view/modify their own drawers
   - Cannot view other cashiers' drawers
   - Cannot perform supervisor actions

2. **Supervisor Access:**
   - Can view all drawers
   - Can open drawers for any cashier
   - Can approve/reject closings
   - Can make adjustments
   - Can transfer between drawers

3. **Audit Trail:**
   - All operations are logged
   - Adjustments require reason and reference
   - Transfers are tracked in cash_movements
   - Approval/rejection actions are recorded

---

## Vault Balance Source

### How Vault Balances are Calculated

Vault balances are computed from the **accounting ledger** (journal_lines table), not stored directly.

**Calculation Method:**
1. Identify vault accounts in Chart of Accounts (e.g., "VAULT_RWF", "VAULT_USD")
2. Calculate balance per currency: `SUM(debit) - SUM(credit)` for posted journal entries
3. Balance represents actual cash in vault

**Example Query Logic:**
```sql
SELECT COALESCE(SUM(jl.debit), 0) - COALESCE(SUM(jl.credit), 0) AS vault_balance
FROM journal_lines jl
JOIN journal_entries je ON je.id = jl.journal_entry_id
JOIN accounts a ON a.id = jl.account_id
WHERE a.code = 'VAULT_RWF'
  AND je.status = 'POSTED'
  AND jl.currency_id = 1;
```

**Important Notes:**
- Vault balance is the **source of truth** for available cash
- Opening drawer amounts cannot exceed vault balance
- Vault → Drawer transfers are recorded in journal entries
- Vault balances update automatically with transactions

**Alternative Source (if using day inventory):**
Some systems also track vault in `day_currency_inventory` table, but the ledger is the authoritative source.

---

## Integration with Other APIs

### Cash Movements

When a drawer is opened, cash movements are automatically created:
- Movement type: `FLOAT_IN`
- Reference: Drawer opening
- Amount: Opening balance per currency

When adjustments are made:
- Movement type: `ADJUSTMENT`
- Reference: Adjustment reference number
- Amount: Adjustment amount

When transfers occur:
- Source: `TRANSFER_OUT`
- Destination: `TRANSFER_IN`

### FX Transactions

FX transactions require an open drawer:
- Validates drawer exists before transaction
- Updates `currentBalance` automatically
- Creates cash movement records

### Day Closing

Day closing requires all drawers to be closed:
- Validates no open drawers before closing day
- Includes drawer data in day close report
- Calculates variances
- Links drawers to day close via `businessDate`

**Business Date Link:**
- Each drawer has a `businessDate` field
- Day closing uses `businessDate` to group drawers
- Drawers must be closed before day closing can complete

---

## Status Codes Reference

| Status | Description |
|--------|-------------|
| `OPEN` | Drawer is currently open and active |
| `PENDING_APPROVAL` | Drawer closing submitted, awaiting supervisor approval |
| `CLOSED` | Drawer has been closed and approved |

---

## Currency Balance Fields

| Field | Description |
|-------|-------------|
| `openingBalance` | Initial amount when drawer opened |
| `currentBalance` | Running balance (updated with transactions) |
| `closingBalance` | Physical count when drawer closed (null if open) |
| `expectedBalance` | System-calculated balance (same as currentBalance when closing) |
| `variance` | Difference: closingBalance - expectedBalance |
| `varianceStatus` | "OK" (variance = 0), "SHORT" (negative), "OVER" (positive) |

**Note:** `currentBalance` is automatically updated when:
- FX transactions occur
- Cash movements are recorded
- Adjustments are made
- Transfers occur

---

## Variance Handling

### Variance Status Values

- **OK**: Variance is zero (perfect match)
- **SHORT**: Closing balance is less than expected (negative variance)
- **OVER**: Closing balance is more than expected (positive variance)

### Acceptable Variance Limits

Configure in system settings:
- Default: ±0.00 (zero tolerance)
- Can be set per currency
- Can be set per drawer/user

### Handling Variances

1. **Small Variance (Within Limit):**
   - Supervisor can approve directly
   - Adjustment may be created automatically

2. **Large Variance (Exceeds Limit):**
   - Supervisor should investigate
   - May require recount
   - May require adjustment entry

3. **Zero Variance:**
   - Auto-approved (if configured)
   - No adjustment needed

---

## Rate Limiting

Currently, no rate limiting is enforced. However, best practices:
- Don't poll drawer status more than once per minute
- Cache opening suggestions for 5-10 minutes
- Batch operations when possible

---

## Support

For issues or questions:
1. Check error messages for specific validation failures
2. Verify authentication token is valid
3. Ensure user has required permissions
4. Check vault balances before opening drawers
5. Review drawer status before operations
6. Verify business date is correct
7. Check variance calculations if closing issues occur

---

**Last Updated:** January 2026  
**Version:** 2.1 (Production-Ready)  
**API Base:** `/api/v1/cash-drawers`

