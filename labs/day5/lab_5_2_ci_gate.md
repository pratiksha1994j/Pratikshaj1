# Lab 5.2: Evals as a CI gate (Everyone)

**Goal:** turn this week's evals into a merge gate: a pull request that makes the assistant worse is blocked.

Files: `RunEvals.java`, `CiGate.java`, `thresholds.json`, `github_actions_eval_gate.yml`

```bash
./lab run CiGate results/eval_summary.sample.json   # the sample: RED, exit code 1
./lab run RunEvals --offline                        # retrieval metrics + every test not tagged live
./lab run CiGate                                    # reads results/eval_summary.json
./lab run RunEvals                                  # everything, API calls and the bank (./bank start)
```

`RunEvals` runs the test suites in a child Maven process and reads the JUnit XML reports.
`unit_test_pass_rate` includes the tests tagged `lab`: by today they should pass.

## Steps

1. Run the gate on the sample summary. Which metrics block the merge?
2. Run the offline evals and the gate on your squad's code. Fix or explain every FAIL.
3. Review `thresholds.json` as a squad. Is each threshold one the client would sign? Change one only with a reason.
4. Copy `github_actions_eval_gate.yml` to `.github/workflows/eval-gate.yml` in your squad repo. Offline evals run
   on every pull request; live evals run with the `run-evals` label and nightly, with the `ANTHROPIC_API_KEY` secret.
5. Optional: run the full evals once and put the summary in your readout.

## Done when

`./lab run CiGate` is GREEN on your offline summary, and the workflow file is in your repo.

Metrics missing from the summary show as SKIPPED, not PASS. Discuss: is SKIPPED good enough for a merge?
