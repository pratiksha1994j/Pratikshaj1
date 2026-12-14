# ClearLedger Bank: Failed Transaction Turnaround Policy (FTT-2026)

> Synthetic training document. ClearLedger Bank is fictional.

## 1. ATM cash not dispensed
- If the account is debited and cash is not dispensed at a ClearLedger ATM, the amount must be auto-reversed within T+5 business days (T is the transaction date).
- For other-bank ATMs, reversal depends on the acquiring bank and must happen within T+5 business days.
- If the reversal is late, the bank pays the customer compensation of INR 100 per day of delay, credited without the customer having to ask.

## 2. UPI debit without beneficiary credit
- Auto-reversal within T+1 business day.
- Compensation of INR 100 per day of delay after T+1.

## 3. Card transaction declined but account debited
- Auto-reversal within T+5 business days.

## 4. What an assistant should tell the customer
- Confirm the transaction status from the core system before quoting any date.
- Quote the reversal date as a date, not as "a few days".
- Never promise compensation for a channel this policy does not cover.
