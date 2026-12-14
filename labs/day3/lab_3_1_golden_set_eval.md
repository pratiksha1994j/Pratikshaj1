# Lab 3.1: Golden-set eval with code graders (Testers lead)

**Goal:** turn the 22 golden questions into a repeatable eval of the policy assistant (Lab 2.4), with
graders you trust because they have tests of their own.

Files: `Graders.java` (code graders) and `src/test/java/com/clearledger/labs/day3/PolicyQaEvalTest.java`
Golden set: `data/golden/policy_qa_golden.jsonl`

```bash
./lab test PolicyQaEvalTest          # grader tests, free
./lab live -Dtest=PolicyQaEvalTest   # one test per golden question, 22 Claude calls
```

## Steps

1. TODO 1 `gradeCitation()`: pass only if every citation names a real policy file and the expected file is
   among them. A citation of a made-up file fails.
2. TODO 2 `gradeNoPan()`: fail any answer containing a 12 to 19 digit number, with single spaces or dashes
   allowed between groups. "Card ending 4657" and "INR 2,499" must pass.
3. Run the offline tests until all 4 pass.
4. Run the live suite once. Which questions fail, and which grader caught them? Add `gradeCitation` to the
   live test once your developer's `Rag.answer()` returns citations.

## Done when

`./lab test PolicyQaEvalTest` passes 4 of 4, and you have a list of the live failures with the grader that
caught each.

Prefer code graders: cheap, fast, repeatable. Keep LLM-as-judge (Lab 3.2) for what a rule cannot check.
Developers: the live failures are your bug list for `Rag.java`.
