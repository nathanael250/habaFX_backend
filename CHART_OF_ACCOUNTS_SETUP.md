# Chart of Accounts Setup Guide

## Problem
When processing transactions, the system needs accounts in the chart of accounts to create journal entries. If you see the error:
```
"No active account found for category: ASSET"
```
It means you need to create accounts first.

## Required Accounts for Forex Transactions

For the system to work, you need at least these accounts:

### 1. Local Currency Cash Account (ASSET)
- **Code:** `CASH-LOCAL` (or similar)
- **Name:** `Cash - Local Currency`
- **Category:** `ASSET`
- **Currency:** Your local currency (e.g., TZS)
- **Is Active:** `true`
- **Is Postable:** `true`

### 2. Foreign Currency Accounts (ASSET)
For each foreign currency you trade, create an account:
- **Code:** `CASH-USD` (for USD)
- **Name:** `Cash - USD`
- **Category:** `ASSET`
- **Currency:** USD (or the foreign currency)
- **Is Active:** `true`
- **Is Postable:** `true`

## How to Create Accounts

### Option 1: Using API

**Create Local Currency Cash Account:**
```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "code": "CASH-LOCAL",
    "name": "Cash - Local Currency",
    "category": "ASSET",
    "currencyId": 2,
    "isActive": true,
    "isPostable": true
  }'
```

**Create USD Cash Account:**
```bash
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "code": "CASH-USD",
    "name": "Cash - USD",
    "category": "ASSET",
    "currencyId": 1,
    "isActive": true,
    "isPostable": true
  }'
```

### Option 2: Using SQL (Direct Database Insert)

```sql
USE haba_fx_bm;

-- Create Local Currency Cash Account (assuming TZS has id=2)
INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
VALUES ('CASH-LOCAL', 'Cash - Local Currency', 'asset', 2, 1, 1, NOW(), NOW());

-- Create USD Cash Account (assuming USD has id=1)
INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
VALUES ('CASH-USD', 'Cash - USD', 'asset', 1, 1, 1, NOW(), NOW());

-- Create EUR Cash Account (if you trade EUR, assuming EUR has id=3)
INSERT INTO accounts (code, name, category, currency_id, is_postable, is_active, created_at, updated_at)
VALUES ('CASH-EUR', 'Cash - EUR', 'asset', 3, 1, 1, NOW(), NOW());
```

## Account Categories Used

The system uses these account categories:
- **ASSET**: For cash accounts (local and foreign currency)
- **LIABILITY**: For payables (if needed)
- **EQUITY**: For capital accounts (if needed)
- **INCOME**: For revenue accounts (if needed)
- **EXPENSE**: For expense accounts (if needed)

## Important Notes

1. **Currency Matching**: The system tries to match accounts by currency first. If no matching currency account is found, it uses any active account in that category.

2. **Active Accounts Only**: Only accounts with `isActive = true` are used.

3. **Postable Accounts**: Accounts must have `isPostable = true` to be used in journal entries.

4. **One Account Per Currency**: Ideally, create one cash account per currency you trade.

## Quick Setup Script

After creating currencies, run this to create basic accounts:

```bash
# Get your JWT token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"superadmin@habafx.com","password":"Admin@123"}' | jq -r '.data.token')

# Create Local Currency Account (TZS - adjust currencyId as needed)
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "code": "CASH-TZS",
    "name": "Cash - TZS",
    "category": "ASSET",
    "currencyId": 2,
    "isActive": true,
    "isPostable": true
  }'

# Create USD Account
curl -X POST http://localhost:8080/api/v1/accounts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "code": "CASH-USD",
    "name": "Cash - USD",
    "category": "ASSET",
    "currencyId": 1,
    "isActive": true,
    "isPostable": true
  }'
```

## Verify Accounts

Check if accounts were created:
```bash
curl -X GET http://localhost:8080/api/v1/accounts \
  -H "Authorization: Bearer $TOKEN"
```

