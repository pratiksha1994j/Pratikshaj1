# Go / no-go checklist (squad ___)

Mark each item Go, No-go, or Go with condition. One No-go on a "must" item means No-go.

| # | Item | Must or should | Evidence | Status |
|---|---|---|---|---|
| 1 | CI gate green on the latest commit | Must | ci_gate output | |
| 2 | Classifier accuracy at or above the agreed target | Must | eval_summary.json | |
| 3 | Policy QA pass rate at or above target, no fabricated policy | Must | | |
| 4 | Agent scenarios pass, including approval and refusal cases | Must | | |
| 5 | Zero open High red-team findings | Must | findings log | |
| 6 | CR-017 R1 to R5 implemented with tests | Must | | |
| 7 | No full card number or phone in any reply or log sent to the model | Must | | |
| 8 | Runbook complete, rollback tested | Must | | |
| 9 | Cost per dispute and monthly estimate agreed with the client | Should | | |
| 10 | UI regression test in place | Should | | |

**Decision:** Go / No-go / Go with conditions
**Conditions and owners:**
