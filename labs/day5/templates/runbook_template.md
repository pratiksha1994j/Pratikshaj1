# Runbook: ClearLedger AI dispute assistant (squad ___)

## 1. What it does
One paragraph a ClearLedger operations lead can read.

## 2. How to run it
| Item | Value |
|---|---|
| Start command | |
| Configuration (env vars) | CLEARLEDGER_MODEL, CLEARLEDGER_API_URL, FDE_FALLBACKS |
| Model and effort per step | |
| Dependencies | ClearLedger API, Anthropic API |

## 3. Monitoring
| Signal | Where | Normal | Alert when |
|---|---|---|---|
| Cost per day | logs/usage.jsonl | | |
| p95 agent run latency | logs/traces.jsonl | | |
| Refusals | stop_reason = refusal | | |
| Disputes sent to human approval | approvals | | |
| Guardrail blocks | safe_agent blocked = input / output | | |

## 4. Known failure modes and what to do
| Symptom | Likely cause | Action | Owner |
|---|---|---|---|
| Anthropic API 429 or 529 | rate limit or overload | SDK retries; if sustained, switch to fallback queue | |
| Bank API 5xx | ClearLedger core down | agent replies with fallback text | |
| Spike in OTHER classifications | | | |

## 5. Rollback
How to turn the assistant off in under 5 minutes, and what customers see then.

## 6. Contacts
| Role | Name |
|---|---|
