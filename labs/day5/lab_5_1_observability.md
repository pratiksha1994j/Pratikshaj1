# Lab 5.1: Observability, caching and batch (Everyone)

**Goal:** know what the week cost and where the time went, and find the two cheapest savings: caching and batch.

```bash
./lab run Observability --sample   # synthetic logs in labs/day5/sample_logs, offline
./lab run Observability            # your own logs/usage.jsonl and logs/traces.jsonl
./lab run CachingDemo              # 3 API calls: token count, then the same long prompt twice
./lab run BatchDemo submit         # optional: 40 tickets through the Message Batches API
./lab run BatchDemo results <id>
```

`logs/usage.jsonl` gets one line per Claude call (written by `Llm.create`), `logs/traces.jsonl` one line per
span (written by `Tracing.span` in the agent).

## Steps

1. Run the report on the sample logs first, then on your own.
2. Which tag cost the most? Why? What is the p95 latency of one agent turn, and of one whole run?
3. What share of input tokens came from cache reads? Run `CachingDemo`: does the second call read from the
   cache? If both show 0 cache tokens, the prefix is below the model's minimum; say so in your readout.
4. Estimate the cost of 10,000 disputes a month at today's numbers. Put the number and your assumptions in
   the readout.
5. Optional: submit the batch and compare its accuracy and cost with Lab 2.2.

## Done when

Your readout has a cost per dispute, a monthly estimate, a p95 latency, and one caching or batch saving
with a number.

Developers: check that every agent run writes `agent.run` with a customer id (CR-017 R5).
Testers: check the tool error counts against your red-team findings.
