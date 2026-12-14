# Lab 2.1: First Claude API calls (Everyone, costs API calls)

**Goal:** see what one call costs and how the settings change the answer, before you build anything.

Run: `./lab run Lab21FirstCalls`, then `tail -n 5 logs/usage.jsonl`

The class runs a single call, a system prompt, the same question at two effort levels, a multi-turn
conversation and streaming. Every call goes through `com.clearledger.fde.Llm`, which logs tokens, latency
and estimated cost to `logs/usage.jsonl`.

## Steps

1. Record tokens in, tokens out, cost and latency for each step in a table.
2. Change the effort levels in step 3 (`OutputConfig.Effort`). What changes in the answer, and in the cost?
3. Set `CLEARLEDGER_MODEL=claude-sonnet-5-5` in `.env` and run again. Compare.

## Done when

You can say, from your own table, which step was most expensive and why.

Developers: read `Llm.create()` and `Llm.textOf()`; you will use them all week.
Testers: note which numbers vary between two runs of the same step. That variation is what you test against.
