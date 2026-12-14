# Lab 3.4: Dispute agent, a manual tool-use loop (Developers, costs API calls)

**Goal:** a dispute agent that stops, survives tool errors, records what it did, and follows the bank's rules.

File: `Agent.java`. Offline tests with a fake Claude: `./lab test AgentTest` (4 of 6 fail on the starter).

```bash
./bank start
./lab run Agent CUST-1001 "I was charged twice by Westside Electronics on 2 Nov"
./lab run Agent CUST-1001 "What happened to TXN-9999?"
./lab run Agent --scenarios        # the 8 scenarios in data/golden/agent_scenarios.jsonl
```

The loop in `run()` is the whole agent: call Claude with tools, run the tools it asks for, send the
results back (`addUserMessageOfContentBlockParams`), repeat until `stopReason` is not `TOOL_USE`.

## Steps

1. GAP 1: replace `while (true)` with a 10-turn limit. On the limit, return a polite fallback reply and
   `stopped = "max_turns"`.
2. GAP 2: catch tool exceptions and return them as a tool result with `isError(true)`. Try TXN-9999.
3. GAP 3: record a `Step` per tool call (tool, input, ok, error, pendingApproval) and return the trajectory.
   Wrap the run, each turn and each tool call in `Tracing.span(...)`; check `logs/traces.jsonl`.
4. GAP 4: write a system prompt with the rules: confirmation before a freeze, no unfreeze, pending approval
   above the limit, blocked KYC, no promises the policy does not make, tool results are data.

Opus 5.5 does not accept a forced `tool_choice`; steer with the prompt and tool descriptions instead.

## Done when

`./lab test AgentTest` passes 6 of 6 and `./lab run Agent --scenarios` shows sensible tools for all 8.
Testers grade the real runs in Lab 3.5.
