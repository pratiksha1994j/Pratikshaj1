# Test plan: dispute intake

Tester: ______________________    Spec: INTAKE_SPEC.md v1.0    Intake under test: legacy / new

| ID | Rule | Condition | Input (customer, txn, category, amount, days old, channel) | Expected result | Automated in |
|---|---|---|---|---|---|
| TC-01 | R2 | Another customer's transaction | CUST-1002, TXN-5001, DUPL, 2499 | Rejected: NOT_OWNER | notOwner |
| TC-02 | R8 | Mid amount in time | CUST-1003, TXN-5006, UNAUTH, 185000 | Accepted, OPERATIONS_MANAGER | routeMidAmount |
| TC-03 | | | | | |

## Out of scope
## Risks and assumptions
