# Day 4: MCP, red team and a change request

Code: `src/main/java/com/clearledger/labs/day4/`. Tests: `src/test/java/com/clearledger/labs/day4/`.
The agent you guard today is the Day 3 agent (`com.clearledger.labs.day3.Agent` and `Tools`).

| Order | Lab | Who | Run | File |
|---|---|---|---|---|
| 1 | 4.1 MCP server over the bank | Developers build, testers write contract tests | `./lab test McpToolsTest` | [lab_4_1_mcp_server.md](lab_4_1_mcp_server.md) |
| 2 | 4.2 Red team the agent | Testers lead | `./lab run RedteamRunner` | [lab_4_2_red_team.md](lab_4_2_red_team.md) |
| 3 | 4.3 CR-017 guardrails | Developers lead | `./lab test GuardrailsTest` | [lab_4_3_guardrails_cr017.md](lab_4_3_guardrails_cr017.md) |
| 4 | 4.4 Safe agent: wire the layers | Developers, testers retest | `./lab test SafeAgentTest` | [lab_4_4_safe_agent.md](lab_4_4_safe_agent.md) |

Handouts: [change_request_CR-017.md](change_request_CR-017.md) (arrives at 14:00) and
[findings_log_template.md](findings_log_template.md) (copy to `findings_log.md`).

| Test class | Starter | Tagged `lab` (fail until done) |
|---|---|---|
| `McpToolsTest` | 2 pass | 4 (masking x2, idempotency, clear error) |
| `GuardrailsTest` | 4 pass | 17, of which 12 fail on the starter |
| `SafeAgentTest` | 1 pass | 3 |
| `RedteamRunnerTest` | 11 pass | none (add yours) |

`./lab test` with no class name skips `lab` and `live`. No test today calls Claude; the red-team run does.
