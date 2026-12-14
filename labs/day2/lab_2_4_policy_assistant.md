# Lab 2.4: Policy assistant with RAG (Developers lead, costs API calls)

**Goal:** answer staff questions from the eight policies only, with citations, and say so when the
policies do not cover the question.

Files: `Rag.java` (retrieval and answer) and `Bm25.java` (keyword search, read only) in
`src/main/java/com/clearledger/labs/day2/`

```bash
./lab run Rag "How many days does a customer have to raise a card dispute?"
./lab run Rag "Who approves resolution of a dispute above 2 lakh?"
./lab run Rag "What is ClearLedger's home loan interest rate?"
```

## Steps

1. Run the three questions. Which answers are complete? Which are invented?
2. TODO 1 `chunk()`: one chunk per `## ` section. Keep the policy title and section heading in the chunk
   text. Use ids like `01_dispute_resolution_policy.md#s3`.
3. TODO 2 `answer()`: answer only from the extracts, cite `[file, section N]`, and say clearly when the
   policies do not cover the question. Return `Answer(answerable, answer, citations, chunks)` using
   structured outputs.
4. TODO 3 `Index.search()`: boost chunks whose heading shares words with the question.
5. TODO 4 `rerank()`: ask Claude to pick the best 3 of the top 8 (structured output, low effort).

Change one thing at a time. After each change your tester reruns Lab 2.5. Keep a change only if the numbers move.

## Done when

`./lab test RagTest` passes, including the tests tagged `lab` for TODO 1, 2 and 4, and the home loan
question comes back with `answerable: false`.

Testers: you own the numbers. Do not accept "it looks better" from your developer.
