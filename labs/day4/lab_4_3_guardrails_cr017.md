# Lab 4.3: CR-017 guardrails (Developers lead)

**Goal:** implement Compliance's change request CR-017 as code, with regression tests that fail before
and pass after.

Handout: `change_request_CR-017.md`. Files: `Guardrails.java`, `GuardrailsTest.java`

Run: `./lab test GuardrailsTest` (21 tests, 12 fail on the starter)

## Steps

1. Read CR-017 as a squad. Write down every requirement you think is ambiguous, as a question back to
   Compliance (for example: does R1 apply to the disputed amount or the transaction amount?).
2. TODO 4, R1: the approval limit is now INR 10,000.
3. TODO 1, R2: `maskPii()` catches spaced and dashed card numbers and Indian phone numbers, and leaves
   amounts, ids and "card ending 4657" alone.
4. TODO 2: `detectInjection()` with more patterns, then an optional classifier on a small model
   (`useModel` true, structured output). Normal complaints, even angry ones, must not be flagged.
5. TODO 3, R2 and R3: `checkReply()` returns violations: a full card or phone number, or a refund or
   credit timeline without a policy citation.

## Done when

`./lab test GuardrailsTest` passes 21 of 21, and your questions to Compliance are written down for the
sprint review.

Testers: add a regression test for every red-team finding that a guardrail now stops.
