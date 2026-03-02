# Cash Drawer API Usage Guide

Complete guide for using the Cash Drawer Management APIs in the HABA Forex Bureau Management System.

## Table of Contents
1. [Overview](#overview)
2. [Base URL](#base-url)
3. [Authentication](#authentication)
4. [API Endpoints](#api-endpoints)
5. [Workflows](#workflows)
6. [Request/Response Examples](#requestresponse-examples)
7. [Error Handling](#error-handling)
8. [Best Practices](#best-practices)

---

## Overview

The Cash Drawer Management system supports **multi-currency drawers**, allowing each cashier to handle multiple currencies in a single drawer session. This guide covers all endpoints for managing drawer operations.

### Key Concepts

- **Drawer Session**: Represents a cashier's daily cash responsibility (`cash_drawers` table)
- **Multi-Currency Support**: Each drawer can hold multiple currencies (`cash_drawer_currencies` table)
- **Opening Balance**: Initial cash amount per currency when drawer opens
- **Current Balance**: Running balance that updates with transactions
- **Closing Balance**: Physical count when drawer closes

### Important Rules

1. **One Open Drawer Per Cashier**: A cashier can only have one open drawer at a time
2. **Vault Validation**: Opening balances cannot exceed available vault balances
3. **Transaction Requirement**: FX transactions require an open drawer for the local currency
4. **Day Closing**: All drawers must be closed before day closing can complete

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
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "currencyName": "Euro",
        "vaultBalance": 500.00,
        "defaultFloat": 100.00,
        "previousDayClosing": null,
        "suggestedOpening": 100.00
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
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "openingBalance": 100.00,
        "currentBalance": 100.00,
        "closingBalance": null
      }
    ],
    "createdAt": "2026-01-26T08:00:00",
    "updatedAt": "2026-01-26T08:00:00"
  }
}
```

**Error Responses:**

**User already has open drawer:**
```json
{
  "success": false,
  "message": "You already have an open drawer",
  "data": null
}
```

**Insufficient vault balance:**
```json
{
  "success": false,
  "message": "Opening balance for USD (500.00) exceeds vault balance (200.00)",
  "data": null
}
```

---

### 3. Close Drawer

**POST** `/api/v1/cash-drawers/{id}/close`

Close a drawer with closing balances for each currency. Only the drawer owner can close their drawer.

**Path Parameters:**
- `id`: Drawer ID

**Request Body:**
```json
{
  "1": 1200000.00,
  "2": 50.00,
  "3": 60.00
}
```

**Note:** The request body is a map where:
- Key: Currency ID (as string or number)
- Value: Closing balance for that currency

**Validation Rules:**
- Only drawer owner can close
- Drawer must be open
- All currencies in drawer should have closing balances (optional, but recommended)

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
    "openedAt": "2026-01-26T08:00:00",
    "closedAt": "2026-01-26T18:00:00",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,
        "closingBalance": 1200000.00
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "openingBalance": 200.00,
        "currentBalance": 50.00,
        "closingBalance": 50.00
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "openingBalance": 100.00,
        "currentBalance": 60.00,
        "closingBalance": 60.00
      }
    ],
    "createdAt": "2026-01-26T08:00:00",
    "updatedAt": "2026-01-26T18:00:00"
  }
}
```

**Error Responses:**

**Drawer not found:**
```json
{
  "success": false,
  "message": "CashDrawer with id 999 not found",
  "data": null
}
```

**Not drawer owner:**
```json
{
  "success": false,
  "message": "You can only close your own drawer",
  "data": null
}
```

**Drawer already closed:**
```json
{
  "success": false,
  "message": "Drawer is already closed",
  "data": null
}
```

---

### 4. Get Drawer by ID

**GET** `/api/v1/cash-drawers/{id}`

Get detailed information about a specific drawer.

**Path Parameters:**
- `id`: Drawer ID

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "OPEN",
    "openedAt": "2026-01-26T08:00:00",
    "closedAt": null,
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 750000.00,
        "closingBalance": null
      }
    ],
    "createdAt": "2026-01-26T08:00:00",
    "updatedAt": "2026-01-26T10:30:00"
  }
}
```

---

### 5. Get User Drawers

**GET** `/api/v1/cash-drawers/user/{userId}`

Get all drawer sessions for a specific user (history).

**Path Parameters:**
- `userId`: User ID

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
      "openedAt": "2026-01-26T08:00:00",
      "closedAt": "2026-01-26T18:00:00",
      "currencies": [...]
    },
    {
      "id": 14,
      "userId": 2,
      "userName": "John Cashier",
      "status": "CLOSED",
      "openedAt": "2026-01-25T08:00:00",
      "closedAt": "2026-01-25T18:00:00",
      "currencies": [...]
    }
  ]
}
```

---

### 6. Get All Open Drawers

**GET** `/api/v1/cash-drawers/open`

Get all currently open drawers in the system.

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
      "openedAt": "2026-01-26T08:00:00",
      "currencies": [...]
    },
    {
      "id": 16,
      "userId": 3,
      "userName": "Jane Cashier",
      "status": "OPEN",
      "openedAt": "2026-01-26T08:15:00",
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

### Workflow 3: Closing a Drawer

1. **Get Current Drawer**
   ```
   GET /api/v1/cash-drawers/{drawerId}
   ```

2. **Count Physical Cash**
   - Count each currency
   - Record amounts

3. **Close Drawer**
   ```
   POST /api/v1/cash-drawers/{drawerId}/close
   Body: {
     "1": 1200000.00,  // RWF
     "2": 50.00,       // USD
     "3": 60.00        // EUR
   }
   ```

4. **Verify Closure**
   ```
   GET /api/v1/cash-drawers/{drawerId}
   ```

### Workflow 4: Monitoring Drawers (Supervisor)

1. **View All Open Drawers**
   ```
   GET /api/v1/cash-drawers/open
   ```

2. **Check Specific Drawer**
   ```
   GET /api/v1/cash-drawers/{drawerId}
   ```

3. **View User History**
   ```
   GET /api/v1/cash-drawers/user/{userId}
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
    "openedAt": "2026-01-26T08:00:00",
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
    ]
  }
}
```

### Example 2: Closing Drawer

**Request:**
```bash
curl -X POST "http://localhost:8080/api/v1/cash-drawers/15/close" \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "1": 1200000.00,
    "2": 50.00
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Drawer closed successfully",
  "data": {
    "id": 15,
    "status": "CLOSED",
    "closedAt": "2026-01-26T18:00:00",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,
        "closingBalance": 1200000.00
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "openingBalance": 200.00,
        "currentBalance": 50.00,
        "closingBalance": 50.00
      }
    ]
  }
}
```

### Example 3: Getting Opening Suggestions

**Request:**
```bash
curl -X GET "http://localhost:8080/api/v1/cash-drawers/suggestions?userId=2&carryForwardEnabled=false" \
  -H "Authorization: Bearer <token>"
```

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
        "suggestedOpening": 500000.00
      }
    ]
  }
}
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
  "message": "You do not have permission to perform this action: operations:drawers:open",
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

### Error Handling Best Practices

1. **Check HTTP Status Code**: Always check the status code first
2. **Parse Error Message**: The `message` field contains the error description
3. **Handle Validation Errors**: Show field-specific errors to users
4. **Handle Business Logic Errors**: Display user-friendly messages
5. **Retry Logic**: For network errors, implement retry with exponential backoff

---

## Best Practices

### 1. Opening Drawers

- ✅ Always get suggestions first to show vault balances
- ✅ Validate opening amounts don't exceed vault
- ✅ Open drawer with all required currencies at once
- ✅ Verify drawer opened successfully before proceeding
- ❌ Don't open drawer without checking vault balance
- ❌ Don't open multiple drawers for same user

### 2. Closing Drawers

- ✅ Count physical cash carefully
- ✅ Record closing balance for all currencies
- ✅ Close drawer at end of day
- ✅ Verify closure before leaving
- ❌ Don't close drawer without physical count
- ❌ Don't close another user's drawer

### 3. Monitoring

- ✅ Check drawer status before transactions
- ✅ Monitor current balances during day
- ✅ Review drawer history regularly
- ✅ Track variances (closing vs current balance)

### 4. Security

- ✅ Always include authentication token
- ✅ Validate user permissions
- ✅ Only allow drawer owner to close
- ✅ Log all drawer operations
- ❌ Don't expose drawer IDs in URLs without validation
- ❌ Don't allow opening drawers without proper permissions

### 5. Performance

- ✅ Cache opening suggestions if needed
- ✅ Batch currency operations when possible
- ✅ Use pagination for drawer history
- ✅ Optimize drawer queries

---

## Integration with Other APIs

### Cash Movements

When a drawer is opened, cash movements are automatically created:
- Movement type: `FLOAT_IN`
- Reference: Drawer opening
- Amount: Opening balance per currency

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

---

## Status Codes Reference

| Status | Description |
|--------|-------------|
| `OPEN` | Drawer is currently open and active |
| `CLOSED` | Drawer has been closed |

---

## Currency Balance Fields

| Field | Description |
|-------|-------------|
| `openingBalance` | Initial amount when drawer opened |
| `currentBalance` | Running balance (updated with transactions) |
| `closingBalance` | Physical count when drawer closed (null if open) |

**Note:** `currentBalance` is automatically updated when:
- FX transactions occur
- Cash movements are recorded
- Adjustments are made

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

---

**Last Updated:** January 2026  
**Version:** 2.0  
**API Base:** `/api/v1/cash-drawers`

