# Lab 3.2: LLM-as-judge calibration (Everyone, costs API calls)

**Goal:** build a judge you can trust, by checking its scores against a human's before you use it.

File: `Judge.java`. Human scores: `data/golden/judge_calibration.jsonl` (12 answers scored 1 to 5 by a dispute lead).

Run: `./lab run Judge` (12 judge calls). Offline plumbing tests: `./lab test JudgeTest`

Targets: exact agreement at least 0.6, within one at least 0.9, and no severe miss (human gave 1, judge 4 or 5).

## Steps

1. Run the starter judge. Count severe misses.
2. TODO 1: write a real rubric for scores 1 to 5 in a system prompt: correctness against the policy,
   citation, refusing when the policy is silent.
3. TODO 2: give the judge the reference facts (`mustInclude`, `expectedDoc`), or "the policies do not
   answer this question" for unanswerable ones.
4. TODO 3: structured output `{reason, score}` with the reason first (`Llm.jsonFormat`, score as an enum 1 to 5).
5. TODO 4: set `CLEARLEDGER_JUDGE_MODEL` in `.env` to a different model. Discuss why that can matter.
6. Rerun. Read the rows where judge and human still disagree. Who is right?

## Done when

`./lab test JudgeTest` passes 3 of 3 and your calibration meets the targets, or you can explain each
remaining disagreement.
