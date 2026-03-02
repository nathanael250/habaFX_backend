# Multi-Currency Drawer System - Frontend Integration Guide

## 📋 Table of Contents
1. [Overview](#overview)
2. [What Changed](#what-changed)
3. [API Endpoints](#api-endpoints)
4. [Request/Response Formats](#requestresponse-formats)
5. [Workflow Examples](#workflow-examples)
6. [Error Handling](#error-handling)
7. [Integration Checklist](#integration-checklist)

---

## 🎯 Overview

The drawer system has been upgraded to support **multi-currency drawers**. Previously, each drawer could only handle one currency. Now, a single drawer can manage multiple currencies simultaneously, which matches how real forex bureaus operate.

### Key Improvements
- ✅ **One drawer = Multiple currencies** (RWF, USD, EUR, etc.)
- ✅ **Vault balance validation** (prevents opening with more than available)
- ✅ **Smart suggestions** (based on vault balance and default float)
- ✅ **Carry-forward support** (use previous day's closing balance)
- ✅ **Automatic balance tracking** (updates with each transaction)

---

## 🔄 What Changed

### Before (Old System)
```typescript
// Old: One drawer per currency
POST /api/v1/cash-drawers/open
{
  "currencyId": 1,
  "openingBalance": 500000
}
```

### After (New System)
```typescript
// New: Multiple currencies in one drawer
POST /api/v1/cash-drawers/open
{
  "currencies": [
    { "currencyId": 1, "openingBalance": 500000 },
    { "currencyId": 2, "openingBalance": 200 },
    { "currencyId": 3, "openingBalance": 100 }
  ]
}
```

### Response Structure Changed
```typescript
// Old response
{
  "id": 1,
  "currencyId": 1,
  "currencyCode": "RWF",
  "openingBalance": 500000,
  "closingBalance": null
}

// New response
{
  "id": 1,
  "currencies": [
    {
      "currencyId": 1,
      "currencyCode": "RWF",
      "openingBalance": 500000,
      "currentBalance": 500000,
      "closingBalance": null
    },
    {
      "currencyId": 2,
      "currencyCode": "USD",
      "openingBalance": 200,
      "currentBalance": 200,
      "closingBalance": null
    }
  ]
}
```

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api/v1/cash-drawers
```

### Authentication
All endpoints require JWT authentication. Include the token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

---

## 🔍 API Endpoints Details

### 1. Get Opening Suggestions

**Endpoint:** `GET /api/v1/cash-drawers/suggestions`

Get suggested opening amounts for a drawer based on vault balances, default floats, and previous day closing.

**Query Parameters:**
- `userId` (optional): User ID to open drawer for. If not provided, uses current user.
- `carryForwardEnabled` (optional, default: false): Whether to use previous day's closing balance.

**Response:**
```typescript
{
  "success": true,
  "message": "Operation successful",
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
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "vaultBalance": 300.00,
        "defaultFloat": 100.00,
        "suggestedOpening": 100.00,
        "previousDayClosing": null
      }
    ]
  }
}
```

**Example Request:**
```typescript
// Get suggestions for current user
const response = await fetch('/api/v1/cash-drawers/suggestions?carryForwardEnabled=false', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
});

// Get suggestions for specific user (supervisor opening for cashier)
const response = await fetch('/api/v1/cash-drawers/suggestions?userId=2&carryForwardEnabled=true', {
  method: 'GET',
  headers: {
    'Authorization': `Bearer ${token}`,
    'Content-Type': 'application/json'
  }
});
```

---

### 2. Open Drawer

**Endpoint:** `POST /api/v1/cash-drawers/open`

Open a drawer with multiple currencies. The system validates that opening amounts don't exceed vault balances.

**Request Body:**
```typescript
{
  "currencies": [
    {
      "currencyId": 1,           // Required: Currency ID
      "openingBalance": 500000    // Required: Opening balance (must be >= 0)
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

**Query Parameters:**
- `userId` (optional): User ID to open drawer for. If not provided, uses current user. Requires supervisor permission if different from current user.

**Response:**
```typescript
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
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "openingBalance": 100.00,
        "currentBalance": 100.00,
        "closingBalance": null
      }
    ],
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T08:00:00"
  }
}
```

**Example Request:**
```typescript
// Open drawer for current user
const openDrawer = async (currencies) => {
  const response = await fetch('/api/v1/cash-drawers/open', {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      currencies: currencies
    })
  });
  
  const result = await response.json();
  if (!result.success) {
    throw new Error(result.message);
  }
  return result.data;
};

// Usage
const drawer = await openDrawer([
  { currencyId: 1, openingBalance: 500000 },
  { currencyId: 2, openingBalance: 200 },
  { currencyId: 3, openingBalance: 100 }
]);
```

**Supervisor Opening for Cashier:**
```typescript
// Supervisor opens drawer for cashier
const openDrawerForCashier = async (cashierId, currencies) => {
  const response = await fetch(`/api/v1/cash-drawers/open?userId=${cashierId}`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${supervisorToken}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      currencies: currencies
    })
  });
  
  return await response.json();
};
```

---

### 3. Close Drawer

**Endpoint:** `POST /api/v1/cash-drawers/{id}/close`

Close a drawer by providing closing balances for each currency. The system calculates over/short differences.

**Request Body:**
```typescript
{
  "1": 1200000.00,  // Currency ID -> Closing balance
  "2": 50.00,
  "3": 60.00
}
```

**Response:**
```typescript
{
  "success": true,
  "message": "Drawer closed successfully",
  "data": {
    "id": 15,
    "userId": 2,
    "userName": "John Cashier",
    "status": "CLOSED",
    "openedAt": "2026-01-25T08:00:00",
    "closedAt": "2026-01-25T18:00:00",
    "currencies": [
      {
        "currencyId": 1,
        "currencyCode": "RWF",
        "openingBalance": 500000.00,
        "currentBalance": 1200000.00,  // System calculated
        "closingBalance": 1200000.00,  // User entered
        // Difference: 0 (balanced)
      },
      {
        "currencyId": 2,
        "currencyCode": "USD",
        "openingBalance": 200.00,
        "currentBalance": 200.00,
        "closingBalance": 50.00,
        // Difference: -150 (shortage)
      },
      {
        "currencyId": 3,
        "currencyCode": "EUR",
        "openingBalance": 100.00,
        "currentBalance": 100.00,
        "closingBalance": 60.00,
        // Difference: -40 (shortage)
      }
    ],
    "createdAt": "2026-01-25T08:00:00",
    "updatedAt": "2026-01-25T18:00:00"
  }
}
```

**Example Request:**
```typescript
const closeDrawer = async (drawerId, closingBalances) => {
  const response = await fetch(`/api/v1/cash-drawers/${drawerId}/close`, {
    method: 'POST',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(closingBalances)
  });
  
  const result = await response.json();
  if (!result.success) {
    throw new Error(result.message);
  }
  return result.data;
};

// Usage
const closingBalances = {
  1: 1200000.00,  // RWF
  2: 50.00,       // USD
  3: 60.00        // EUR
};
const closedDrawer = await closeDrawer(15, closingBalances);
```

---

### 4. Get Drawer by ID

**Endpoint:** `GET /api/v1/cash-drawers/{id}`

Get detailed information about a specific drawer including all currency balances.

**Response:** Same structure as open/close drawer response.

**Example:**
```typescript
const getDrawer = async (drawerId) => {
  const response = await fetch(`/api/v1/cash-drawers/${drawerId}`, {
    method: 'GET',
    headers: {
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  });
  
  const result = await response.json();
  return result.data;
};
```

---

### 5. Get User Drawers

**Endpoint:** `GET /api/v1/cash-drawers/user/{userId}`

Get all drawers (open and closed) for a specific user.

**Response:**
```typescript
{
  "success": true,
  "message": "Operation successful",
  "data": [
    {
      "id": 15,
      "userId": 2,
      "userName": "John Cashier",
      "status": "OPEN",
      "currencies": [...],
      ...
    },
    {
      "id": 14,
      "userId": 2,
      "userName": "John Cashier",
      "status": "CLOSED",
      "currencies": [...],
      ...
    }
  ]
}
```

---

### 6. Get All Open Drawers

**Endpoint:** `GET /api/v1/cash-drawers/open`

Get all currently open drawers in the system (for supervisors).

**Response:** Same structure as user drawers endpoint.

---

## 📝 Request/Response Formats

### Open Drawer Request
```typescript
interface CurrencyOpening {
  currencyId: number;      // Required
  openingBalance: number;  // Required, must be >= 0
}

interface OpenCashDrawerRequest {
  currencies: CurrencyOpening[];  // Required, at least one currency
}
```

### Close Drawer Request
```typescript
// Map of currency ID to closing balance
interface CloseDrawerRequest {
  [currencyId: string]: number;
}
```

### Drawer Response
```typescript
interface CurrencyBalance {
  currencyId: number;
  currencyCode: string;
  openingBalance: number;
  currentBalance: number;    // System calculated from transactions
  closingBalance: number | null;  // User entered at closing
}

interface CashDrawerResponse {
  id: number;
  userId: number;
  userName: string;
  status: "OPEN" | "CLOSED";
  currencies: CurrencyBalance[];
  openedAt: string;
  closedAt: string | null;
  createdAt: string;
  updatedAt: string;
}
```

### Suggestion Response
```typescript
interface CurrencySuggestion {
  currencyId: number;
  currencyCode: string;
  vaultBalance: number;        // Available in vault
  defaultFloat: number;       // System default
  suggestedOpening: number;   // Recommended amount
  previousDayClosing: number | null;  // If carry-forward enabled
}

interface DrawerOpeningSuggestionResponse {
  userId: number;
  userName: string;
  carryForwardEnabled: boolean;
  suggestions: CurrencySuggestion[];
}
```

---

## 🔄 Workflow Examples

### Workflow 1: Supervisor Opens Drawer for Cashier

```typescript
// Step 1: Get suggestions
const getSuggestions = async (cashierId) => {
  const response = await fetch(
    `/api/v1/cash-drawers/suggestions?userId=${cashierId}&carryForwardEnabled=false`,
    {
      headers: { 'Authorization': `Bearer ${supervisorToken}` }
    }
  );
  const result = await response.json();
  return result.data.suggestions;
};

// Step 2: Display suggestions to supervisor
const suggestions = await getSuggestions(cashierId);
// Show: Currency | Vault Balance | Suggested | Open Amount (editable)

// Step 3: Supervisor adjusts amounts and opens
const currencies = suggestions.map(s => ({
  currencyId: s.currencyId,
  openingBalance: s.suggestedOpening  // Or adjusted amount
}));

const drawer = await openDrawerForCashier(cashierId, currencies);
console.log('Drawer opened:', drawer);
```

### Workflow 2: Cashier Opens Own Drawer

```typescript
// Step 1: Get suggestions
const suggestions = await fetch('/api/v1/cash-drawers/suggestions', {
  headers: { 'Authorization': `Bearer ${cashierToken}` }
}).then(r => r.json());

// Step 2: Cashier reviews and confirms
const currencies = suggestions.data.suggestions.map(s => ({
  currencyId: s.currencyId,
  openingBalance: s.suggestedOpening
}));

// Step 3: Open drawer
const drawer = await openDrawer(currencies);
```

### Workflow 3: Close Drawer with Counting

```typescript
// Step 1: Get current drawer
const drawer = await getDrawer(drawerId);

// Step 2: Cashier counts physical cash
// Display form with:
// Currency | Current Balance | Counted Amount (input)

// Step 3: Submit closing balances
const closingBalances = {
  [drawer.currencies[0].currencyId]: 1200000.00,  // Counted RWF
  [drawer.currencies[1].currencyId]: 50.00,        // Counted USD
  [drawer.currencies[2].currencyId]: 60.00       // Counted EUR
};

// Step 4: Close drawer
const closedDrawer = await closeDrawer(drawerId, closingBalances);

// Step 5: Calculate and display differences
drawer.currencies.forEach(currency => {
  const difference = currency.closingBalance - currency.currentBalance;
  if (difference !== 0) {
    console.log(`${currency.currencyCode}: ${difference > 0 ? 'Over' : 'Short'} ${Math.abs(difference)}`);
  }
});
```

### Workflow 4: Transaction Updates Drawer Automatically

```typescript
// When processing FX transaction, drawer balances update automatically
// No manual API call needed - handled by backend

// But you can check current balances:
const drawer = await getDrawer(drawerId);
drawer.currencies.forEach(currency => {
  console.log(`${currency.currencyCode}: ${currency.currentBalance}`);
});
```

---

## ⚠️ Error Handling

### Common Errors

#### 1. Vault Balance Exceeded
```typescript
{
  "success": false,
  "message": "Opening balance for RWF (600,000.00) exceeds vault balance (500,000.00)",
  "data": null
}
```

**Handling:**
```typescript
try {
  await openDrawer(currencies);
} catch (error) {
  if (error.message.includes('exceeds vault balance')) {
    // Show error to user, suggest reducing amount
    alert('Insufficient vault balance. Please reduce opening amount.');
  }
}
```

#### 2. Drawer Already Open
```typescript
{
  "success": false,
  "message": "You already have an open drawer",
  "data": null
}
```

**Handling:**
```typescript
try {
  await openDrawer(currencies);
} catch (error) {
  if (error.message.includes('already have an open drawer')) {
    // Redirect to existing drawer or show close option
    const openDrawers = await getOpenDrawers();
    // Show existing drawer
  }
}
```

#### 3. Drawer Not Open
```typescript
{
  "success": false,
  "message": "No open drawer found for user",
  "data": null
}
```

**Handling:**
```typescript
try {
  // Process transaction
} catch (error) {
  if (error.message.includes('No open drawer')) {
    // Prompt user to open drawer first
    alert('Please open a drawer before processing transactions.');
  }
}
```

#### 4. Validation Errors
```typescript
{
  "success": false,
  "message": "At least one currency is required",
  "data": null
}
```

**Handling:**
```typescript
// Validate before sending request
if (!currencies || currencies.length === 0) {
  alert('Please select at least one currency');
  return;
}

currencies.forEach(c => {
  if (c.openingBalance < 0) {
    alert('Opening balance cannot be negative');
    return;
  }
});
```

---

## ✅ Integration Checklist

### Frontend Implementation Steps

- [ ] **Update Drawer Opening UI**
  - [ ] Replace single currency input with multi-currency form
  - [ ] Add "Get Suggestions" button
  - [ ] Display vault balances and suggested amounts
  - [ ] Allow supervisor to adjust amounts
  - [ ] Validate amounts don't exceed vault balance

- [ ] **Update Drawer Display**
  - [ ] Show all currencies in drawer view
  - [ ] Display opening, current, and closing balances per currency
  - [ ] Show status (OPEN/CLOSED) clearly

- [ ] **Update Drawer Closing UI**
  - [ ] Show current balance for each currency
  - [ ] Allow cashier to input counted amounts
  - [ ] Calculate and display over/short differences
  - [ ] Highlight discrepancies (red for shortage, green for overage)

- [ ] **Update Transaction Processing**
  - [ ] Ensure drawer is open before allowing transactions
  - [ ] Show current drawer balances after transactions
  - [ ] Display which currency was affected

- [ ] **Update Dashboard/Reports**
  - [ ] Show multi-currency drawer status
  - [ ] Display balances per currency
  - [ ] Include all currencies in drawer reports

- [ ] **Error Handling**
  - [ ] Handle vault balance exceeded errors
  - [ ] Handle drawer already open errors
  - [ ] Handle drawer not open errors
  - [ ] Show user-friendly error messages

- [ ] **Testing**
  - [ ] Test opening drawer with multiple currencies
  - [ ] Test vault balance validation
  - [ ] Test carry-forward functionality
  - [ ] Test closing drawer with counting
  - [ ] Test transaction balance updates
  - [ ] Test supervisor opening for cashier

---

## 🔧 Helper Functions

### TypeScript Helper Functions

```typescript
// Get currency name by ID
const getCurrencyName = (currencyId: number, currencies: Currency[]) => {
  return currencies.find(c => c.id === currencyId)?.code || 'Unknown';
};

// Calculate difference (over/short)
const calculateDifference = (current: number, closing: number) => {
  return closing - current;
};

// Format currency amount
const formatCurrency = (amount: number, currencyCode: string) => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: currencyCode
  }).format(amount);
};

// Check if drawer is balanced
const isDrawerBalanced = (drawer: CashDrawerResponse) => {
  return drawer.currencies.every(c => {
    if (c.closingBalance === null) return true;
    return c.currentBalance === c.closingBalance;
  });
};

// Get total drawer value (convert to base currency)
const getTotalDrawerValue = async (drawer: CashDrawerResponse, baseCurrencyId: number) => {
  // You'll need exchange rates for this
  // Implementation depends on your rate service
  let total = 0;
  for (const currency of drawer.currencies) {
    if (currency.currencyId === baseCurrencyId) {
      total += currency.currentBalance;
    } else {
      // Convert using exchange rate
      // total += convertCurrency(currency.currentBalance, currency.currencyId, baseCurrencyId);
    }
  }
  return total;
};
```

---

## 📊 UI Component Examples

### Drawer Opening Form (React Example)

```tsx
const DrawerOpeningForm = () => {
  const [suggestions, setSuggestions] = useState<CurrencySuggestion[]>([]);
  const [currencies, setCurrencies] = useState<CurrencyOpening[]>([]);
  const [loading, setLoading] = useState(false);

  const loadSuggestions = async () => {
    setLoading(true);
    try {
      const response = await fetch('/api/v1/cash-drawers/suggestions', {
        headers: { 'Authorization': `Bearer ${token}` }
      });
      const result = await response.json();
      setSuggestions(result.data.suggestions);
      
      // Initialize currencies with suggestions
      setCurrencies(result.data.suggestions.map(s => ({
        currencyId: s.currencyId,
        openingBalance: s.suggestedOpening
      })));
    } catch (error) {
      alert('Failed to load suggestions');
    } finally {
      setLoading(false);
    }
  };

  const handleBalanceChange = (currencyId: number, balance: number) => {
    setCurrencies(prev => prev.map(c => 
      c.currencyId === currencyId 
        ? { ...c, openingBalance: balance }
        : c
    ));
  };

  const handleOpen = async () => {
    try {
      const response = await fetch('/api/v1/cash-drawers/open', {
        method: 'POST',
        headers: {
          'Authorization': `Bearer ${token}`,
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ currencies })
      });
      const result = await response.json();
      if (result.success) {
        alert('Drawer opened successfully');
        // Navigate to drawer view
      }
    } catch (error) {
      alert('Failed to open drawer');
    }
  };

  return (
    <div>
      <button onClick={loadSuggestions} disabled={loading}>
        Get Suggestions
      </button>
      
      <table>
        <thead>
          <tr>
            <th>Currency</th>
            <th>Vault Balance</th>
            <th>Suggested</th>
            <th>Opening Amount</th>
          </tr>
        </thead>
        <tbody>
          {suggestions.map(s => (
            <tr key={s.currencyId}>
              <td>{s.currencyCode}</td>
              <td>{formatCurrency(s.vaultBalance, s.currencyCode)}</td>
              <td>{formatCurrency(s.suggestedOpening, s.currencyCode)}</td>
              <td>
                <input
                  type="number"
                  value={currencies.find(c => c.currencyId === s.currencyId)?.openingBalance || 0}
                  onChange={(e) => handleBalanceChange(s.currencyId, parseFloat(e.target.value))}
                  max={s.vaultBalance}
                  min={0}
                />
              </td>
            </tr>
          ))}
        </tbody>
      </table>
      
      <button onClick={handleOpen}>Open Drawer</button>
    </div>
  );
};
```

### Drawer Status Display

```tsx
const DrawerStatus = ({ drawer }: { drawer: CashDrawerResponse }) => {
  return (
    <div>
      <h3>Drawer #{drawer.id} - {drawer.userName}</h3>
      <p>Status: <strong>{drawer.status}</strong></p>
      <p>Opened: {new Date(drawer.openedAt).toLocaleString()}</p>
      
      <table>
        <thead>
          <tr>
            <th>Currency</th>
            <th>Opening</th>
            <th>Current</th>
            <th>Closing</th>
            <th>Difference</th>
          </tr>
        </thead>
        <tbody>
          {drawer.currencies.map(c => {
            const difference = c.closingBalance 
              ? c.closingBalance - c.currentBalance 
              : null;
            
            return (
              <tr key={c.currencyId}>
                <td>{c.currencyCode}</td>
                <td>{formatCurrency(c.openingBalance, c.currencyCode)}</td>
                <td>{formatCurrency(c.currentBalance, c.currencyCode)}</td>
                <td>
                  {c.closingBalance 
                    ? formatCurrency(c.closingBalance, c.currencyCode)
                    : '-'}
                </td>
                <td style={{ 
                  color: difference === null ? 'black' : 
                         difference === 0 ? 'green' : 'red'
                }}>
                  {difference !== null 
                    ? `${difference > 0 ? '+' : ''}${formatCurrency(difference, c.currencyCode)}`
                    : '-'}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </div>
  );
};
```

---

## 🎓 Best Practices

1. **Always Get Suggestions First**
   - Don't hardcode opening amounts
   - Let the system suggest based on vault balance

2. **Validate Before Submitting**
   - Check amounts don't exceed vault balance
   - Ensure at least one currency is selected
   - Validate all amounts are non-negative

3. **Show Clear Feedback**
   - Display vault balances clearly
   - Highlight when amounts exceed available
   - Show over/short differences prominently

4. **Handle Errors Gracefully**
   - Show user-friendly error messages
   - Provide actionable next steps
   - Don't lose user input on errors

5. **Update UI After Operations**
   - Refresh drawer status after opening/closing
   - Update balances after transactions
   - Show real-time current balances

---

## 📞 Support

If you encounter any issues or need clarification:
1. Check the API response for detailed error messages
2. Verify your request format matches the examples
3. Ensure you have the correct permissions
4. Check that vault accounts exist in the system

---

## 🔗 Related Documentation

- [RBAC Frontend Guide](./RBAC_FRONTEND_GUIDE.md) - For permission checks
- [Migration Script](./migration_multi_currency_drawer.sql) - Database migration
- API Documentation - For other endpoints

---

**Last Updated:** January 2026
**Version:** 2.0 (Multi-Currency Drawer System)

