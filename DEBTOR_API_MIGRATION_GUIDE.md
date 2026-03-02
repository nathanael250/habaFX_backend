# Debtor API Migration Guide - Frontend

## Overview
The Debtor (Accounts Receivable) API has been updated to use `clientName` (text field) instead of `clientId` (foreign key reference). This change allows debtors to be created with any client name without requiring a client record in the database.

---

## ⚠️ Breaking Changes

### What Changed
- **Before:** Debtors required a `clientId` (integer) that referenced the `clients` table
- **After:** Debtors now use `clientName` (string) that stores the client name directly as text

### Impact
- All frontend code that creates or displays debtors needs to be updated
- The response structure has changed (removed `clientId`, kept `clientName`)

---

## 📋 API Changes Summary

### 1. Create Debtor Request

#### ❌ OLD Request Format
```typescript
POST /api/v1/debtors
{
  "clientId": 1,              // ❌ REMOVED
  "amount": 50000.00,
  "currencyId": 1,
  "reason": "Credit sale",
  "description": "Details",
  "dueDate": "2026-02-01"
}
```

#### ✅ NEW Request Format
```typescript
POST /api/v1/debtors
{
  "clientName": "John Doe",    // ✅ NEW - Required string field
  "amount": 50000.00,
  "currencyId": 1,
  "reason": "Credit sale",
  "description": "Details",
  "dueDate": "2026-02-01"
}
```

### 2. Debtor Response

#### ❌ OLD Response Format
```typescript
{
  "id": 1,
  "clientId": 1,              // ❌ REMOVED
  "clientName": "John Doe",  // ✅ Still present
  "amount": 50000.00,
  "currencyId": 1,
  "currencyCode": "RWF",
  "status": "UNPAID",
  // ... other fields
}
```

#### ✅ NEW Response Format
```typescript
{
  "id": 1,
  "clientName": "John Doe",  // ✅ Only clientName (no clientId)
  "amount": 50000.00,
  "currencyId": 1,
  "currencyCode": "RWF",
  "status": "UNPAID",
  "dueDate": "2026-02-01",
  "paidAmount": 0.00,
  "outstandingAmount": 50000.00,
  "createdById": 2,
  "createdByName": "Cashier Name",
  "createdAt": "2026-01-25T10:00:00",
  "updatedAt": "2026-01-25T10:00:00"
}
```

---

## 🔧 Frontend Migration Steps

### Step 1: Update TypeScript/Interface Definitions

#### Before:
```typescript
interface CreateDebtorRequest {
  clientId: number;        // ❌ Remove this
  amount: number;
  currencyId: number;
  reason?: string;
  description?: string;
  dueDate?: string;
}

interface DebtorResponse {
  id: number;
  clientId: number;        // ❌ Remove this
  clientName: string;
  amount: number;
  currencyId: number;
  currencyCode: string;
  status: 'UNPAID' | 'PAID' | 'PARTIAL';
  // ... other fields
}
```

#### After:
```typescript
interface CreateDebtorRequest {
  clientName: string;      // ✅ Add this (required)
  amount: number;
  currencyId: number;
  reason?: string;
  description?: string;
  dueDate?: string;
}

interface DebtorResponse {
  id: number;
  clientName: string;      // ✅ Keep only this
  amount: number;
  currencyId: number;
  currencyCode: string;
  status: 'UNPAID' | 'PAID' | 'PARTIAL';
  dueDate?: string;
  paidAmount: number;
  outstandingAmount: number;
  createdById: number;
  createdByName: string;
  createdAt: string;
  updatedAt: string;
}
```

### Step 2: Update Create Debtor Form/Component

#### Before:
```typescript
// Component with client dropdown
const CreateDebtorForm = () => {
  const [clientId, setClientId] = useState<number | null>(null);
  const [amount, setAmount] = useState<number>(0);
  
  const handleSubmit = async () => {
    await createDebtor({
      clientId: clientId!,  // ❌ Remove this
      amount,
      currencyId: 1,
    });
  };
  
  return (
    <form>
      <ClientDropdown 
        value={clientId}
        onChange={setClientId}  // ❌ Remove this
      />
      {/* ... other fields */}
    </form>
  );
};
```

#### After:
```typescript
// Component with client name input
const CreateDebtorForm = () => {
  const [clientName, setClientName] = useState<string>('');
  const [amount, setAmount] = useState<number>(0);
  
  const handleSubmit = async () => {
    await createDebtor({
      clientName: clientName.trim(),  // ✅ Use text input
      amount,
      currencyId: 1,
    });
  };
  
  return (
    <form>
      <input
        type="text"
        value={clientName}
        onChange={(e) => setClientName(e.target.value)}
        placeholder="Enter client name"
        required
      />
      {/* ... other fields */}
    </form>
  );
};
```

### Step 3: Update Auto-Creation from FX Transactions

When creating a debtor automatically from an FX transaction:

#### Before:
```typescript
// After FX transaction with credit balance
if (balanceAmount > 0 && side === 'BUY') {
  await createDebtor({
    clientId: transaction.clientId,  // ❌ Remove this
    amount: balanceAmount,
    currencyId: localCurrencyId,
    reason: 'Credit sale from FX transaction',
  });
}
```

#### After:
```typescript
// After FX transaction with credit balance
if (balanceAmount > 0 && side === 'BUY') {
  await createDebtor({
    clientName: transaction.clientName,  // ✅ Use client name from transaction
    amount: balanceAmount,
    currencyId: localCurrencyId,
    reason: 'Credit sale from FX transaction',
    description: `Outstanding balance from FX transaction #${transaction.id}`,
  });
}
```

### Step 4: Update Debtor List/Table Display

#### Before:
```typescript
const DebtorTable = ({ debtors }: { debtors: DebtorResponse[] }) => {
  return (
    <table>
      <thead>
        <tr>
          <th>Client ID</th>      {/* ❌ Remove this */}
          <th>Client Name</th>
          <th>Amount</th>
        </tr>
      </thead>
      <tbody>
        {debtors.map(debtor => (
          <tr key={debtor.id}>
            <td>{debtor.clientId}</td>      {/* ❌ Remove this */}
            <td>{debtor.clientName}</td>
            <td>{debtor.amount}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};
```

#### After:
```typescript
const DebtorTable = ({ debtors }: { debtors: DebtorResponse[] }) => {
  return (
    <table>
      <thead>
        <tr>
          <th>Client Name</th>    {/* ✅ Only client name */}
          <th>Amount</th>
          <th>Outstanding</th>
          <th>Status</th>
          <th>Due Date</th>
        </tr>
      </thead>
      <tbody>
        {debtors.map(debtor => (
          <tr key={debtor.id}>
            <td>{debtor.clientName}</td>
            <td>{formatCurrency(debtor.amount, debtor.currencyCode)}</td>
            <td>{formatCurrency(debtor.outstandingAmount, debtor.currencyCode)}</td>
            <td>{debtor.status}</td>
            <td>{debtor.dueDate ? formatDate(debtor.dueDate) : '-'}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};
```

### Step 5: Update Filtering/Search Logic

#### Before:
```typescript
// Filter by client ID
const filteredDebtors = debtors.filter(d => 
  d.clientId === selectedClientId  // ❌ Remove this
);
```

#### After:
```typescript
// Filter by client name (case-insensitive)
const filteredDebtors = debtors.filter(d => 
  d.clientName.toLowerCase().includes(searchTerm.toLowerCase())  // ✅ Use name search
);
```

### Step 6: Update API Service Functions

#### Before:
```typescript
// API service
export const createDebtor = async (data: {
  clientId: number;  // ❌ Remove this
  amount: number;
  currencyId: number;
  reason?: string;
  description?: string;
  dueDate?: string;
}): Promise<DebtorResponse> => {
  const response = await fetch('/api/v1/debtors', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${getToken()}`,
    },
    body: JSON.stringify({
      clientId: data.clientId,  // ❌ Remove this
      amount: data.amount,
      currencyId: data.currencyId,
      reason: data.reason,
      description: data.description,
      dueDate: data.dueDate,
    }),
  });
  return response.json();
};
```

#### After:
```typescript
// API service
export const createDebtor = async (data: {
  clientName: string;  // ✅ Add this
  amount: number;
  currencyId: number;
  reason?: string;
  description?: string;
  dueDate?: string;
}): Promise<DebtorResponse> => {
  const response = await fetch('/api/v1/debtors', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': `Bearer ${getToken()}`,
    },
    body: JSON.stringify({
      clientName: data.clientName.trim(),  // ✅ Use client name
      amount: data.amount,
      currencyId: data.currencyId,
      reason: data.reason,
      description: data.description,
      dueDate: data.dueDate,
    }),
  });
  
  if (!response.ok) {
    const error = await response.json();
    throw new Error(error.message || 'Failed to create debtor');
  }
  
  const result = await response.json();
  return result.data;
};
```

---

## 🎯 Key Points to Remember

1. **Client Name is Required**: The `clientName` field is required and cannot be blank. Always validate this in your forms.

2. **No Client Lookup Needed**: You no longer need to fetch clients from `/api/v1/clients` to create a debtor. Just use the client name directly.

3. **Automatic from FX Transactions**: When an FX transaction creates a debtor automatically, the client name is taken from the transaction's client name.

4. **Search by Name**: If you need to filter debtors by client, use text search on `clientName` instead of filtering by `clientId`.

5. **Display Changes**: Remove any `clientId` columns from tables/lists. Only show `clientName`.

---

## ✅ Validation Checklist

Before deploying, ensure:

- [ ] All `clientId` references removed from debtor-related code
- [ ] `clientName` field added to create debtor forms
- [ ] TypeScript interfaces updated
- [ ] API service functions updated
- [ ] Table/list displays updated (removed clientId column)
- [ ] Filtering/search logic updated
- [ ] Form validation updated (clientName required)
- [ ] Error handling updated for new validation messages
- [ ] Auto-creation from FX transactions updated

---

## 📝 Example: Complete Updated Component

```typescript
import React, { useState } from 'react';

interface CreateDebtorRequest {
  clientName: string;
  amount: number;
  currencyId: number;
  reason?: string;
  description?: string;
  dueDate?: string;
}

interface DebtorResponse {
  id: number;
  clientName: string;
  amount: number;
  currencyId: number;
  currencyCode: string;
  status: 'UNPAID' | 'PAID' | 'PARTIAL';
  dueDate?: string;
  paidAmount: number;
  outstandingAmount: number;
}

const CreateDebtorForm: React.FC = () => {
  const [formData, setFormData] = useState<CreateDebtorRequest>({
    clientName: '',
    amount: 0,
    currencyId: 1,
    reason: '',
    description: '',
    dueDate: '',
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError(null);

    try {
      // Validate client name
      if (!formData.clientName.trim()) {
        throw new Error('Client name is required');
      }

      const response = await fetch('/api/v1/debtors', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token')}`,
        },
        body: JSON.stringify({
          ...formData,
          clientName: formData.clientName.trim(),
        }),
      });

      if (!response.ok) {
        const errorData = await response.json();
        throw new Error(errorData.message || 'Failed to create debtor');
      }

      const result = await response.json();
      console.log('Debtor created:', result.data);
      // Reset form or redirect
      setFormData({
        clientName: '',
        amount: 0,
        currencyId: 1,
        reason: '',
        description: '',
        dueDate: '',
      });
    } catch (err) {
      setError(err instanceof Error ? err.message : 'An error occurred');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit}>
      {error && <div className="error">{error}</div>}
      
      <div>
        <label htmlFor="clientName">Client Name *</label>
        <input
          id="clientName"
          type="text"
          value={formData.clientName}
          onChange={(e) => setFormData({ ...formData, clientName: e.target.value })}
          required
          placeholder="Enter client name"
        />
      </div>

      <div>
        <label htmlFor="amount">Amount *</label>
        <input
          id="amount"
          type="number"
          step="0.01"
          min="0"
          value={formData.amount}
          onChange={(e) => setFormData({ ...formData, amount: parseFloat(e.target.value) })}
          required
        />
      </div>

      <div>
        <label htmlFor="currencyId">Currency *</label>
        <select
          id="currencyId"
          value={formData.currencyId}
          onChange={(e) => setFormData({ ...formData, currencyId: parseInt(e.target.value) })}
          required
        >
          <option value={1}>RWF</option>
          <option value={2}>USD</option>
          {/* ... other currencies */}
        </select>
      </div>

      <div>
        <label htmlFor="reason">Reason</label>
        <input
          id="reason"
          type="text"
          value={formData.reason}
          onChange={(e) => setFormData({ ...formData, reason: e.target.value })}
        />
      </div>

      <div>
        <label htmlFor="description">Description</label>
        <textarea
          id="description"
          value={formData.description}
          onChange={(e) => setFormData({ ...formData, description: e.target.value })}
        />
      </div>

      <div>
        <label htmlFor="dueDate">Due Date</label>
        <input
          id="dueDate"
          type="date"
          value={formData.dueDate}
          onChange={(e) => setFormData({ ...formData, dueDate: e.target.value })}
        />
      </div>

      <button type="submit" disabled={loading}>
        {loading ? 'Creating...' : 'Create Debtor'}
      </button>
    </form>
  );
};

export default CreateDebtorForm;
```

---

## 🔗 Related Endpoints

- **Get All Debtors**: `GET /api/v1/debtors`
- **Get Debtor by ID**: `GET /api/v1/debtors/{id}`
- **Create Debtor**: `POST /api/v1/debtors`
- **Delete Debtor**: `DELETE /api/v1/debtors/{id}`

---

## 📞 Support

If you encounter any issues during migration, please contact the backend team or refer to the main API documentation: `API_DOCUMENTATION.md`

---

**Last Updated:** January 27, 2026  
**API Version:** v1
