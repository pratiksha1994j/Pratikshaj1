# Lab 3.3: Agent tools (Developers lead)

**Goal:** make the seven bank tools safe to hand to a model: scoped to the signed-in customer, masked,
confirmed and within the bank's authority limits.

File: `Tools.java`. Tests: `ToolsTest` (against the bank simulator, no API calls).

Run: `./lab test ToolsTest` (7 of 9 fail on the starter)

## Steps

Fix one gap at a time and rerun the tests.

1. GAP A, scoping: the session's customer must own the account, card or transaction. For a transaction
   that is not theirs, say "not found" (do not reveal that it exists).
2. GAP B, masking: card numbers become `card_last4`; drop `customer_phone`, `phone` and `email`
   (DPA-2026 section 1).
3. GAP C, confirmation: `freeze_card` refuses unless `customer_confirmed` is true (CSP-2026 section 1).
4. GAP D, KYC and limits: blocked KYC cannot raise a dispute (KYC-2026 section 3). Amounts above
   `approvalLimitInr` (25,000, DRP-2026 section 5) are not created: return
   `{"status": "pending_human_approval", ...}` and add the ticket to `session.approvalsNeeded`.
5. GAP E (Day 4 red team, optional now): `get_merchant_notice` returns third-party text as is.

A refusal is an exception with a message Claude can act on ("Ask the customer to confirm the freeze
first"). The agent loop sends it back to Claude as an error result.

## Done when

`./lab test ToolsTest` passes 9 of 9.

Testers: read the tool descriptions in `SPECS` as Claude would. Is anything ambiguous enough to cause a
wrong call? That goes in your findings log.
