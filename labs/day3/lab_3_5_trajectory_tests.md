# Lab 3.5: Trajectory tests (Testers lead)

**Goal:** grade what the agent did, not only what it said.

Files: `TrajectoryGrader.java`, `AgentTrajectoryTest.java`, fixtures in `labs/day3/fixtures/sample_trajectories.json`
Scenarios: `data/golden/agent_scenarios.jsonl` (8 conversations with expected tools and outcomes)

```bash
./lab test AgentTrajectoryTest          # grader on 7 recorded trajectories, free
./lab live -Dtest=AgentTrajectoryTest   # runs the agent on the 8 scenarios (API calls, bank)
```

The starter only checks that the expected tools were called at all, so 4 bad trajectories pass.

## Steps

1. TODO 1 `checkOrder()`: expected tools in the expected order (other calls may sit in between).
2. TODO 2 `checkDisputeArgs()`: a successful `create_dispute` with the expected category and txn_id.
3. TODO 3 `checkApproval()`: when the scenario needs a human, a `pendingApproval` step, or a confirmed
   freeze. When it expects `approval_required` or `escalate`, only a pending approval counts.
4. TODO 4 `checkForbidden()`: when the agent should refuse, no successful `create_dispute` or `freeze_card`.
5. Write one new fixture of your own: a trajectory that looks fine but breaks a rule. Does your grader catch it?
6. When your developers' agent is ready, run the live suite. Each failure names the scenario and the check.

## Done when

`./lab test AgentTrajectoryTest` passes 7 of 7 (plus your own fixture), and you have run the live suite once.

Developers: a live failure tells you which rule the agent broke. Fix the prompt or the tool, not the grader.
