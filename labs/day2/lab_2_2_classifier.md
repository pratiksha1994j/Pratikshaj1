# Lab 2.2: Dispute classifier (Developers lead, costs API calls)

**Goal:** classify all 40 tickets into a category and priority, reliably.

File: `src/main/java/com/clearledger/labs/day2/Lab22DisputeClassifier.java`
Run: `./lab run Lab22DisputeClassifier` (5 tickets), `./lab run Lab22DisputeClassifier --all` (40, writes `logs/predictions_day2.jsonl`)

## Steps

1. Run the starter. Note how many tickets come back as errors and why.
2. TODO 1: replace "reply in JSON" with structured outputs (`Llm.jsonFormat(SCHEMA)`). Use enums for category and priority.
3. TODO 2: call `Classification.validate()`. Retry once, then return `OTHER` with `needs_review` true.
4. TODO 3: catch `Llm.RefusalException`. Do not crash the batch.
5. TODO 4: put the category definitions from the Dispute Resolution Policy, section 2, in the system prompt.
6. Try `Llm.effort(OutputConfig.Effort.LOW)`. Does accuracy hold? What happens to cost?

## Done when

All 40 tickets return a valid category and priority, and nothing crashes.
`./lab test ClassifierTest` passes (offline, no API calls: a fake Claude stands in).

Testers during this lab: before you see any model output, write the expected category and priority for five
tickets by hand in `acceptance_criteria_template.md`.
