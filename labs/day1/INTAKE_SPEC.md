# Dispute intake: agreed specification (v1.0)

> Handed out after Lab 1.2. It records how ClearLedger answered the questions squads raised in discovery.
> Source policy: `data/policies/01_dispute_resolution_policy.md` (DRP-2026).

Intake decides, before a dispute is logged, whether it can be raised, who approves it and whether the customer gets provisional credit. It never calls the Claude API.

## Inputs and outputs

- Input: `IntakeRequest(customerId, txnId, category, amount, description)`.
- Output: `IntakeResult(accepted, rejections, outOfTime, route, provisionalCredit)`.
- "Today" comes from the `Clock` passed to the constructor, never from the system clock.

## Rules

| Rule | What intake checks | Result when it fails |
|---|---|---|
| R1 | The transaction exists | Reject with `TXN_NOT_FOUND` only. No other rule is checked. |
| R2 | The transaction belongs to the customer raising the dispute | Reject: `NOT_OWNER` |
| R3 | The disputed amount is more than 0 | Reject: `AMOUNT_NOT_POSITIVE` |
| R4 | The disputed amount is not more than the transaction amount | Reject: `AMOUNT_EXCEEDS_TXN` |
| R5 | The category is one of the 8 codes in DRP-2026 section 2 (exact, upper case) | Reject: `UNKNOWN_CATEGORY` |
| R7 | The transaction has no unfinished dispute. Finished means status `closed`, `resolved`, `rejected` or `withdrawn` (any case). Every other status, such as `open` or `under_review`, is unfinished. | Reject: `DUPLICATE_OPEN` |

When R2 to R7 fail, list every failing reason, in the order of the table. A rejected result has `outOfTime = false`, `route = null`, `provisionalCredit = false`.

When every check passes, the dispute is accepted and these rules set the rest:

| Rule | Decision |
|---|---|
| R6 Time limit | Age in days = calendar days from the transaction date to today, both taken in India time (Asia/Kolkata). The limit depends on the channel: `card_online` and `card_pos` 120 days; `upi` and `atm` 30 days; `neft` and `rtgs` 15 days; any other channel 0 days. Age up to and including the limit is in time. Past the limit: accepted, but `outOfTime = true`. |
| R8 Route | By disputed amount: up to and including 25,000 goes to `DISPUTE_ANALYST`; above 25,000 up to and including 2,00,000 goes to `OPERATIONS_MANAGER`; above 2,00,000 goes to `HEAD_OF_OPS_AND_FRU`. An out-of-time dispute goes to at least `OPERATIONS_MANAGER`. |
| R9 Provisional credit | Only for `UNAUTH` and `DUPL`, only when the disputed amount is up to and including 25,000, and never when out of time. |

## Worked examples (today = 14 Dec 2026)

| Request | Expected result |
|---|---|
| CUST-1001, TXN-5002, DUPL, 2,499 | Accepted, in time, `DISPUTE_ANALYST`, provisional credit |
| CUST-1002, TXN-5001, DUPL, 2,499 | Rejected: `NOT_OWNER` |
| CUST-1001, TXN-5003, ATM_FAIL, 10,000 (ATM on 5 Nov, 39 days) | Accepted, out of time, `OPERATIONS_MANAGER`, no credit |
| CUST-1003, TXN-5006, UNAUTH, 1,85,000 | Accepted, in time, `OPERATIONS_MANAGER`, no credit |
| CUST-1001, TXN-9999, DUPL, 100 | Rejected: `TXN_NOT_FOUND` |

## Client answers to discovery questions

1. **Is day 120 still in time?** Yes. The limit is inclusive.
2. **Which calendar?** India time, calendar days, weekends included.
3. **Out of time: reject or accept?** Accept and flag, as DRP-2026 section 3 says. The Operations Manager decides.
4. **Credit when out of time?** No credit until the Operations Manager has reviewed it.
5. **What counts as an open dispute?** Anything not closed, resolved, rejected or withdrawn.
6. **Is 25,000 the analyst's or the manager's?** The analyst's. "Up to 25,000" includes 25,000.
