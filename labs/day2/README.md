# Day 2: Claude API, retrieval and measuring it

All code is Java under `src/main/java/com/clearledger/labs/day2/`. Run any lab with `./lab run <ClassName>`.
Labs marked "costs API calls" need `ANTHROPIC_API_KEY` in `.env`. Everything else runs offline.

| Order | Lab | Who | Run | File |
|---|---|---|---|---|
| 1 | 2.1 First Claude API calls | Everyone | `./lab run Lab21FirstCalls` | [lab_2_1_first_calls.md](lab_2_1_first_calls.md) |
| 2 | 2.2 Dispute classifier | Developers lead | `./lab run Lab22DisputeClassifier --all` | [lab_2_2_classifier.md](lab_2_2_classifier.md) |
| 3 | 2.3 Classifier metrics | Testers lead | `./lab run Lab23ClassifierMetrics` | [lab_2_3_classifier_metrics.md](lab_2_3_classifier_metrics.md) |
| 4 | 2.4 Policy assistant (RAG) | Developers lead | `./lab run Rag "..."` | [lab_2_4_policy_assistant.md](lab_2_4_policy_assistant.md) |
| 5 | 2.5 Retrieval metrics | Testers lead | `./lab run RetrievalMetrics --k 3` | [lab_2_5_retrieval_metrics.md](lab_2_5_retrieval_metrics.md) |

Labs 2.4 and 2.5 run side by side: developers change retrieval, testers measure every change.

Tests for today: `./lab test RagTest` (5 pass now, 5 tagged `lab` fail until the TODOs are done).
`./lab test` (no class name) skips the `lab` and `live` tests, so it stays green while you work.

Worksheet: `acceptance_criteria_template.md` (2.2 and 2.3).
