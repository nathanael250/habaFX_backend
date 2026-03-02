# Multi-Currency Drawer System - Backend Update Summary

## 📋 Overview

This document outlines all backend changes made to implement the multi-currency drawer system. The system has been upgraded from single-currency drawers to support multiple currencies per drawer, matching real-world forex bureau operations.

---

## 🎯 What Was Changed

### Core Architecture Changes

#### 1. **Database Schema Changes**

**New Table: `cash_drawer_currencies`**
- Stores currency-specific balances for each drawer
- Fields:
  - `id` (PK)
  - `drawer_id` (FK → cash_drawers)
  - `currency_id` (FK → currencies)
  - `opening_balance` (decimal 24,6)
  - `current_balance` (decimal 24,6) - Updated automatically with transactions
  - `closing_balance` (decimal 24,6) - Set when drawer is closed
  - `created_at`, `updated_at`

**Modified Table: `cash_drawers`**
- **Removed fields:**
  - `currency_id` (moved to cash_drawer_currencies)
  - `opening_balance` (moved to cash_drawer_currencies)
  - `closing_balance` (moved to cash_drawer_currencies)
- **Kept fields:**
  - `id`, `user_id`, `status`, `opened_at`, `closed_at`, `created_at`, `updated_at`
- **New relationship:**
  - One-to-many with `cash_drawer_currencies`

**Migration Script:** `migration_multi_currency_drawer.sql`
- Creates new table
- Migrates existing data
- Provides rollback instructions

---

#### 2. **New Entities**

**`CashDrawerCurrency.java`**
- Entity for `cash_drawer_currencies` table
- Relationships:
  - Many-to-one with `CashDrawer`
  - Many-to-one with `Currency`
- Auto-initializes `current_balance` with `opening_balance` on creation

**Modified: `CashDrawer.java`**
- Removed currency-specific fields
- Added one-to-many relationship with `CashDrawerCurrency`
- Updated unique constraint (removed `currency_id`)

---

#### 3. **New Repositories**

**`CashDrawerCurrencyRepository.java`**
- Methods:
  - `findByDrawer(CashDrawer)` - Get all currencies for a drawer
  - `findByDrawerAndCurrency(CashDrawer, Currency)` - Get specific currency
  - `findDrawerCurrency(...)` - Query method

**Modified: `CashDrawerRepository.java`**
- Removed currency-based queries:
  - `findByCurrency(Currency)`
  - `findByUserAndCurrencyAndStatus(User, Currency, DrawerStatus)`
- Added:
  - `findLatestClosedDrawerByUser(User)` - For carry-forward logic

**Modified: `JournalLineRepository.java`**
- Added:
  - `findByAccountAndCurrency(Account, Currency)` - For vault balance calculation

---

#### 4. **New Services**

**`VaultBalanceService.java`**
- Calculates vault balances from journal entries
- Methods:
  - `getVaultBalance(Integer currencyId)` - Get vault balance for currency
  - `getAllVaultBalances()` - Get all vault balances
  - `calculateAccountBalance(Account, Currency)` - Calculate account balance
  - `hasSufficientBalance(Integer currencyId, BigDecimal amount)` - Check if vault has enough
  - `findVaultAccount(Currency)` - Find vault account by naming patterns

**Key Logic:**
- Vault balances = `SUM(debit) - SUM(credit)` for ASSET accounts
- Supports multiple vault account naming patterns:
  - `VAULT_RWF`, `VAULT-USD`, `Vault RWF`, etc.
- Only counts POSTED journal entries

**`DrawerFloatService.java`**
- Manages default float amounts per currency
- Methods:
  - `getDefaultFloat(Integer currencyId)` - Get default float for currency
  - `getAllDefaultFloats()` - Get all default floats
  - `calculateSuggestedOpening(Integer currencyId, BigDecimal vaultBalance)` - Calculate suggestion
  - `calculateAllSuggestedOpenings(Map<Integer, BigDecimal>)` - Calculate all suggestions

**Key Logic:**
- Default floats stored in-memory (can be moved to database later)
- Suggested opening = `min(default_float, vault_balance)`

---

#### 5. **Updated Services**

**`CashDrawerService.java` - Major Refactor**

**New Methods:**
- `getOpeningSuggestions(Integer userId, Boolean carryForwardEnabled)`
  - Returns vault balances, default floats, previous day closing
  - Supports carry-forward from previous day's closing balance
  - Returns `DrawerOpeningSuggestionResponse`

- `openDrawer(OpenCashDrawerRequest request, Integer userId)`
  - Validates vault balances for all currencies
  - Creates drawer session
  - Creates `CashDrawerCurrency` entries for each currency
  - Throws error if opening amount exceeds vault balance

- `closeDrawer(Integer drawerId, Integer userId, Map<Integer, BigDecimal> closingBalances)`
  - Accepts closing balances per currency
  - Updates `CashDrawerCurrency.closingBalance` for each currency
  - Sets drawer status to CLOSED

- `getOpenDrawerCurrencyForUser(Integer userId, Integer currencyId)`
  - Returns `CashDrawerCurrency` (not `CashDrawer`)
  - Used by transaction processing
  - Throws `DrawerNotOpenException` if not found

- `updateDrawerCurrencyBalance(CashDrawerCurrency, BigDecimal amount, boolean isIncrease)`
  - Updates `current_balance` when transactions occur
  - Called automatically by `FxTransactionService`

**Removed Methods:**
- `getOpenDrawerForUserAndCurrency(User, Currency)` - Replaced with `getOpenDrawerCurrencyForUser`

**Modified Methods:**
- `mapToResponse(CashDrawer)` - Now maps multiple currencies
- `closeDrawer(...)` - Now accepts closing balances map

**`FxTransactionService.java` - Updated**

**Changes:**
- Uses `getOpenDrawerCurrencyForUser()` instead of `getOpenDrawerForUserAndCurrency()`
- Automatically updates drawer currency balance when transactions occur
- Calls `updateDrawerCurrencyBalance()` after creating cash movement

**Logic:**
- BUY transaction: Decreases local currency balance (cashier pays out)
- SELL transaction: Increases local currency balance (cashier receives)

---

#### 6. **Updated DTOs**

**`OpenCashDrawerRequest.java`**
- **Before:** Single currency with `currencyId` and `openingBalance`
- **After:** List of currencies
  ```java
  List<CurrencyOpening> currencies;
  
  static class CurrencyOpening {
      Integer currencyId;
      BigDecimal openingBalance;
  }
  ```

**`CashDrawerResponse.java`**
- **Before:** Single currency fields (`currencyId`, `currencyCode`, `openingBalance`, `closingBalance`)
- **After:** List of currency balances
  ```java
  List<CurrencyBalance> currencies;
  
  static class CurrencyBalance {
      Integer currencyId;
      String currencyCode;
      BigDecimal openingBalance;
      BigDecimal currentBalance;  // NEW: System calculated
      BigDecimal closingBalance;
  }
  ```

**New DTO: `DrawerOpeningSuggestionResponse.java`**
- Contains suggestions for opening drawer
- Fields:
  - `userId`, `userName`
  - `carryForwardEnabled`
  - `List<CurrencySuggestion> suggestions`
    - `currencyId`, `currencyCode`
    - `vaultBalance`
    - `defaultFloat`
    - `suggestedOpening`
    - `previousDayClosing` (if carry-forward enabled)

---

#### 7. **Updated Controllers**

**`CashDrawerController.java`**

**New Endpoints:**
- `GET /api/v1/cash-drawers/suggestions`
  - Query params: `userId` (optional), `carryForwardEnabled` (optional)
  - Returns opening suggestions

**Modified Endpoints:**
- `POST /api/v1/cash-drawers/open`
  - Now accepts `OpenCashDrawerRequest` with multiple currencies
  - Query param: `userId` (optional, for supervisor opening for cashier)
  - Validates vault balances

- `POST /api/v1/cash-drawers/{id}/close`
  - Now accepts `Map<Integer, BigDecimal>` (currency ID → closing balance)
  - Updates closing balances for all currencies

**Added:**
- Permission checks for supervisor operations
- Better error handling

---

## 🔄 Data Flow

### Opening Drawer Flow

1. **Frontend calls:** `GET /suggestions`
2. **Backend:**
   - Gets vault balances from `VaultBalanceService`
   - Gets default floats from `DrawerFloatService`
   - Gets previous day closing (if carry-forward enabled)
   - Calculates suggested opening amounts
3. **Frontend displays suggestions**
4. **Supervisor adjusts amounts (optional)**
5. **Frontend calls:** `POST /open` with adjusted amounts
6. **Backend:**
   - Validates vault balances
   - Creates `CashDrawer` record
   - Creates `CashDrawerCurrency` records for each currency
   - Returns drawer with all currencies

### Transaction Flow

1. **Transaction created** (BUY/SELL)
2. **Backend:**
   - Gets `CashDrawerCurrency` for user and currency
   - Creates cash movement
   - Updates `CashDrawerCurrency.currentBalance`
   - Creates journal entry

### Closing Drawer Flow

1. **Cashier counts physical cash**
2. **Frontend calls:** `POST /{id}/close` with closing balances
3. **Backend:**
   - Updates `CashDrawerCurrency.closingBalance` for each currency
   - Sets drawer status to CLOSED
   - Returns drawer with all balances (for over/short calculation)

---

## 🔐 Security & Permissions

### Permission Checks

- **Opening drawer for another user:** Requires `operations:drawers:open` permission
- **Opening own drawer:** No special permission required
- **Closing drawer:** User can only close their own drawer

### Validation Rules

1. **Vault Balance Validation:**
   - Opening amount cannot exceed vault balance
   - Checked per currency

2. **Drawer Status Validation:**
   - Cannot open if user already has open drawer
   - Cannot close if drawer is already closed
   - Cannot close another user's drawer

3. **Amount Validation:**
   - Opening balance must be >= 0
   - At least one currency required

---

## 📊 Database Impact

### Data Migration

The migration script:
1. Creates `cash_drawer_currencies` table
2. Migrates existing data from `cash_drawers` to `cash_drawer_currencies`
3. Updates `current_balance` based on `cash_movements`
4. Provides instructions for dropping old columns (commented out for safety)

### Backward Compatibility

- Existing drawers are preserved
- Data is migrated automatically
- Old columns can be dropped after verification (see migration script)

---

## 🧪 Testing Considerations

### Test Scenarios

1. **Opening Drawer:**
   - Open with single currency
   - Open with multiple currencies
   - Open with amount exceeding vault balance (should fail)
   - Open when drawer already open (should fail)
   - Supervisor opening for cashier

2. **Vault Balance:**
   - Calculate vault balance from journal entries
   - Handle missing vault accounts
   - Handle multiple vault account naming patterns

3. **Transactions:**
   - BUY transaction decreases drawer balance
   - SELL transaction increases drawer balance
   - Balance updates automatically

4. **Closing Drawer:**
   - Close with all currencies
   - Close with missing currencies (should handle gracefully)
   - Calculate over/short differences

5. **Carry-Forward:**
   - Use previous day's closing balance
   - Handle no previous drawer (should use default float)

---

## 🐛 Known Issues & Limitations

### Current Limitations

1. **Default Float Storage:**
   - Currently stored in-memory in `DrawerFloatService`
   - Should be moved to database/system settings table

2. **Vault Account Discovery:**
   - Uses pattern matching to find vault accounts
   - Requires vault accounts to follow naming conventions
   - Consider adding explicit vault account configuration

3. **Journal Entry Creation:**
   - Vault → Drawer transfer journal entries not automatically created
   - Should be added for full audit trail

4. **Cash Movement Currency:**
   - `CashMovement` still references `CashDrawer` (not `CashDrawerCurrency`)
   - This is acceptable for audit trail, but currency context is implicit

### Future Enhancements

1. **System Settings:**
   - Store default floats in database
   - Configure vault accounts explicitly
   - Enable/disable carry-forward per bureau

2. **Journal Entries:**
   - Auto-create journal entries for vault → drawer transfers
   - Auto-create journal entries for drawer → vault returns

3. **Reporting:**
   - Enhanced drawer reports with multi-currency support
   - Over/short analysis per currency
   - Drawer performance metrics

4. **Validation:**
   - Minimum opening balance per currency
   - Maximum opening balance per currency
   - Currency-specific rules

---

## 📝 Code Changes Summary

### Files Created

1. `src/main/java/org/haba/habafx/entities/CashDrawerCurrency.java`
2. `src/main/java/org/haba/habafx/repositories/CashDrawerCurrencyRepository.java`
3. `src/main/java/org/haba/habafx/services/VaultBalanceService.java`
4. `src/main/java/org/haba/habafx/services/DrawerFloatService.java`
5. `src/main/java/org/haba/habafx/dto/responses/DrawerOpeningSuggestionResponse.java`
6. `migration_multi_currency_drawer.sql`

### Files Modified

1. `src/main/java/org/haba/habafx/entities/CashDrawer.java`
2. `src/main/java/org/haba/habafx/repositories/CashDrawerRepository.java`
3. `src/main/java/org/haba/habafx/repositories/JournalLineRepository.java`
4. `src/main/java/org/haba/habafx/services/CashDrawerService.java`
5. `src/main/java/org/haba/habafx/services/FxTransactionService.java`
6. `src/main/java/org/haba/habafx/controllers/CashDrawerController.java`
7. `src/main/java/org/haba/habafx/dto/requests/OpenCashDrawerRequest.java`
8. `src/main/java/org/haba/habafx/dto/responses/CashDrawerResponse.java`

---

## 🚀 Deployment Checklist

### Pre-Deployment

- [ ] Backup database
- [ ] Review migration script
- [ ] Test migration on staging database
- [ ] Verify vault accounts exist in Chart of Accounts
- [ ] Verify vault account naming follows patterns

### Deployment Steps

1. **Run Migration Script:**
   ```sql
   -- Execute migration_multi_currency_drawer.sql
   -- Verify data migration
   -- Test queries from script
   ```

2. **Deploy Backend:**
   - Deploy updated JAR/WAR
   - Restart application
   - Verify no compilation errors

3. **Verify Functionality:**
   - Test opening drawer with multiple currencies
   - Test vault balance validation
   - Test transaction balance updates
   - Test closing drawer

4. **Drop Old Columns (After Verification):**
   ```sql
   -- Uncomment and run Step 4 & 5 in migration script
   -- Only after confirming everything works
   ```

### Post-Deployment

- [ ] Monitor error logs
- [ ] Verify drawer operations
- [ ] Check vault balance calculations
- [ ] Test with real transactions

---

## 📚 Related Documentation

- [Frontend Integration Guide](./MULTI_CURRENCY_DRAWER_FRONTEND_GUIDE.md)
- [Migration Script](./migration_multi_currency_drawer.sql)
- [RBAC Frontend Guide](./RBAC_FRONTEND_GUIDE.md)

---

## 🔗 API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/cash-drawers/suggestions` | Get opening suggestions |
| POST | `/api/v1/cash-drawers/open` | Open drawer with multiple currencies |
| POST | `/api/v1/cash-drawers/{id}/close` | Close drawer with closing balances |
| GET | `/api/v1/cash-drawers/{id}` | Get drawer details |
| GET | `/api/v1/cash-drawers/user/{userId}` | Get user's drawers |
| GET | `/api/v1/cash-drawers/open` | Get all open drawers |

---

## ✅ Summary

The multi-currency drawer system has been successfully implemented with:

- ✅ **Multi-currency support** - One drawer handles all currencies
- ✅ **Vault balance integration** - Calculated from journal entries
- ✅ **Smart suggestions** - Based on vault and default float
- ✅ **Carry-forward support** - Use previous day's closing
- ✅ **Automatic balance tracking** - Updates with transactions
- ✅ **Full backward compatibility** - Existing data preserved
- ✅ **Comprehensive validation** - Prevents invalid operations

The system is ready for production use after running the migration script and deploying the updated backend.

---

**Last Updated:** January 2026  
**Version:** 2.0 (Multi-Currency Drawer System)  
**Author:** Backend Development Team


