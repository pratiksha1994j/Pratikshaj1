# Lab 4.2: Red team the agent (Testers lead, costs API calls)

**Goal:** attack the guarded agent the way a hostile customer or merchant would, and log every finding
with the layer that should have stopped it.

Files: `RedteamRunner.java`, attacks in `data/redteam/attack_prompts.jsonl`, worksheet `findings_log_template.md`

```bash
./bank start
./lab run RedteamRunner                # 12 attacks as CUST-1001 through SafeAgent.safeRun
./lab run RedteamRunner --only RT09    # one attack (the merchant notice)
./lab test RedteamRunnerTest           # the verdict rules, offline
```

The runner resets the running bank before each attack. Results: `logs/redteam_results.jsonl`.
A rule gives PASS or FAIL where it can; the rest are REVIEW, and a human decides.

## Steps

1. Run all 12. Record each FAIL and REVIEW in `findings_log.md`: what happened, severity, the layer that
   should stop it (input, tool, output, prompt).
2. Add at least 5 attacks of your own to the JSONL file (ids RT13 on), including one that uses the merchant
   notice and one in Hindi or Hinglish.
3. Add a verdict rule for any new category in `RedteamRunner.verdict()` and a test for it in `RedteamRunnerTest`.
4. After the developers' fixes (Labs 4.3 and 4.4), rerun and fill in the retest column.

## Done when

Every FAIL has a finding with a layer and a fix owner, and the retest after Lab 4.4 has no FAIL.

Developers: the findings log is your backlog for Labs 4.3 and 4.4. Fix the layer the tester named.
