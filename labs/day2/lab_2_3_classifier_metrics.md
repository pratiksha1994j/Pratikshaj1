# Lab 2.3: Classifier metrics (Testers lead)

**Goal:** measure the classifier before anyone says "it works".

File: `src/main/java/com/clearledger/labs/day2/Lab23ClassifierMetrics.java`
Run: `./lab run Lab23ClassifierMetrics` (reads `logs/predictions_day2.jsonl`, offline)
and `./lab run Lab23ClassifierMetrics --consistency 3` (costs API calls)

## Steps

1. TODO 1: `confusionMatrix()`. Print label against prediction.
2. TODO 2: `perClass()`. Precision and recall per category. Which class is weakest?
3. TODO 3: `consistency()`. Run each ticket three times. What share give the same answer every time?
4. TODO 4: read every disagreement. Model wrong, or label wrong? Write your reasoning in the
   disagreements table of `acceptance_criteria_template.md`.

## Done when

You have a per-class table and a list of disagreements, each with a verdict and a reason.
`./lab test ClassifierMetricsTest` passes (offline).

Discussion: if you believe a golden label is wrong, what do you do, and who do you tell?
Developers: pair with a tester on TODO 4. Their verdicts decide what you fix next in Lab 2.2.
