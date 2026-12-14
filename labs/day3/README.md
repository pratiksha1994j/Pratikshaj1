# Day 3: Evals that matter, and the dispute agent

Code: `src/main/java/com/clearledger/labs/day3/`. Tests: `src/test/java/com/clearledger/labs/day3/`.
Start the bank simulator before the agent labs: `./bank start` (the tests start their own copy if none is running).

| Order | Lab | Who | Run | File |
|---|---|---|---|---|
| 1 | 3.1 Golden-set eval with code graders | Testers lead | `./lab test PolicyQaEvalTest` | [lab_3_1_golden_set_eval.md](lab_3_1_golden_set_eval.md) |
| 2 | 3.2 LLM-as-judge calibration | Everyone | `./lab run Judge` | [lab_3_2_judge.md](lab_3_2_judge.md) |
| 3 | 3.3 Agent tools | Developers lead | `./lab test ToolsTest` | [lab_3_3_tools.md](lab_3_3_tools.md) |
| 4 | 3.4 Dispute agent (manual tool-use loop) | Developers | `./lab run Agent CUST-1001 "..."` | [lab_3_4_agent.md](lab_3_4_agent.md) |
| 5 | 3.5 Trajectory tests | Testers lead | `./lab test AgentTrajectoryTest` | [lab_3_5_trajectory_tests.md](lab_3_5_trajectory_tests.md) |

Labs 3.3 and 3.5 run side by side: developers fix the tools and the loop, testers build the grader
that decides whether the agent did the right thing.

| Test class | Starter | Tagged `lab` (fail until done) | Tagged `live` (API calls, `./lab live -Dtest=<Class>`) |
|---|---|---|---|
| `PolicyQaEvalTest` | 2 pass | 2 | 22 golden questions |
| `JudgeTest` | 1 pass | 2 | none (use `./lab run Judge`) |
| `ToolsTest` | 2 pass | 7 | none |
| `AgentTest` | 2 pass | 4 | none |
| `AgentTrajectoryTest` | 3 pass | 4 | 8 agent scenarios |

`./lab test` with no class name skips `lab` and `live`, so the build stays green while you work.
`./lab test <Class>` runs the `lab` tests too. Live tests need `ANTHROPIC_API_KEY`: `./lab live -Dtest=AgentTrajectoryTest`.

Not in the Java edition: the Python edition's Claude Agent SDK demo (`agent_sdk_demo.py`). The Agent SDK has
no Java version; your trainer may show it from the Python edition as a comparison with the manual loop.
