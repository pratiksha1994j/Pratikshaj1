# Lab 2.5: Retrieval metrics (Testers lead, offline)

**Goal:** measure retrieval with numbers, so every change in Lab 2.4 is kept or dropped on evidence.

File: `src/main/java/com/clearledger/labs/day2/RetrievalMetrics.java`
Golden set: `data/golden/policy_qa_golden.jsonl` (questions, expected policy file, facts the answer needs)

```bash
./lab run RetrievalMetrics --k 1
./lab run RetrievalMetrics --k 3
./lab run RetrievalMetrics --k 5
```

| Metric | Question it answers |
|---|---|
| hit@k | Is the right document in the top k chunks? |
| fact_recall@k | Are the facts the answer needs actually in the top k chunks? |
| precision@k | What share of the top k chunks come from the right document? |
| MRR | How high does the first relevant chunk rank, on average? |

## Steps

1. Record the baseline at k = 1, 3 and 5 (starter at k = 3: 27 chunks, hit 1.0, fact recall 0.85).
2. TODO 1 `mrr()`: the average of 1 / rank of the first chunk from the expected file (0 if not in the top 10).
3. TODO 2: make each miss say what is missing: `{qid, doc_hit, missing_facts}`, and list a question when
   the document was found but a fact was not.
4. After each developer change, rerun and add a row:

| Change | k | Chunks | Hit rate | Fact recall | MRR |
|---|---|---|---|---|---|
| Baseline | 3 | 27 | 1.0 | 0.85 | |
| | | | | | |

## Done when

`./lab test RagTest` passes the `mrrIsReported` and `missesSayWhatIsMissing` tests and your table has a row for
every change your developer made.

Question: why does raising k not fix everything?
Developers: read the misses list before your next change. It tells you which chunk lost which fact.
