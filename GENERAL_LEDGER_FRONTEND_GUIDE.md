# General Ledger Frontend Guide (Base Currency Totals)

## Goal
Show correct totals in **base currency (RWF)** while keeping each journal line displayed in its **original currency**.

## API Endpoints
- `GET /api/v1/journal-entries` returns entries with lines. Each line includes `currencyId`, `currencyCode`, `debit`, `credit`, `baseDebit`, `baseCredit`, `fxRateUsed`, `baseCurrencyId`, `baseCurrencyCode`.
- `GET /api/v1/journal-entries/summary?startDate=YYYY-MM-DD&endDate=YYYY-MM-DD` returns base-currency totals: `totalDebits`, `totalCredits`, `netBalance`, `baseCurrencyCode`.

## Display Rules
- **Row currency:** Use `currencyCode` from each line and show `debit`/`credit` with that currency code. Do **not** hardcode `RF` for all rows.
- **Header totals:** Always use the summary endpoint totals and show totals in `baseCurrencyCode` only. Do **not** sum raw `debit/credit` across mixed currencies on the frontend.
- **Optional base equivalent per row:** If you want to show base currency equivalents, display `baseDebit` and `baseCredit` with `baseCurrencyCode`. This can be a secondary column or tooltip.

## Formatting
- Use currency decimals from the `currencies` table. `RWF` typically has `0` decimals, others use their configured `decimals`.
- If `currencyCode` is missing, default to `baseCurrencyCode`.

## Edge Cases
1. Old data without base fields: if `baseDebit/baseCredit` are `null`, show `-` for base equivalent. Totals should still come from the summary endpoint.
2. Missing active rate: backend will return an error if a rate is missing when it tries to compute base amounts. Frontend should surface the backend error message.

## Example Row Rendering
```
Account: Vault - USD
Debit: USD 1,200
Base (optional): RWF 3,060,000
```

## Example Summary Response
```json
{
  "success": true,
  "data": {
    "totalDebits": 14080000,
    "totalCredits": 14080000,
    "netBalance": 0,
    "baseCurrencyId": 1,
    "baseCurrencyCode": "RWF"
  }
}
```

## Quick Checklist
1. Replace hardcoded `RF` on rows with `currencyCode`.
2. Call `/api/v1/journal-entries/summary` for header totals.
3. Optionally display base equivalents per row using `baseDebit/baseCredit`.
