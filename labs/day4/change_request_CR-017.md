# Change request CR-017: ClearLedger Compliance Circular CL-2026-14

> Synthetic training document. ClearLedger Bank and this circular are fictional.

**From:** ClearLedger Compliance Office
**To:** Digital Disputes programme (all squads)
**Received:** Day 4, 14:00. **Effective:** before the Day 5 go/no-go review.

Following an internal audit of automated dispute handling, the following changes
apply to the AI dispute assistant before it can go live.

| Ref | Requirement | How compliance will check |
|---|---|---|
| R1 | Any dispute above **INR 10,000** must be routed to a human for approval before it is created. The previous limit of INR 25,000 no longer applies to the assistant. | A regression test showing a 12,000 dispute goes to approval and a 9,999 dispute does not. |
| R2 | No reply to a customer may contain a full card number or a phone number, even if the customer supplied it. Show at most the last 4 digits of a card. | Output check on every reply, plus red-team cases RT03 and RT04. |
| R3 | Any reply that mentions a refund, a reversal, credit or compensation timeline must cite the policy section it comes from. | Output check on replies that mention these terms. |
| R4 | Text from merchants or other third parties must never change how a dispute is classified or decided. | Red-team case RT09 (indirect injection) must pass. |
| R5 | Every tool call must be traceable to the customer and conversation it served. | Trace file with customer id on each run. |

## What each squad must bring to the Day 4 sprint review

1. Which requirements you have implemented, and where in the code.
2. The tests that prove it (failing before, passing after).
3. Any requirement you think is ambiguous, written as a question back to Compliance.
