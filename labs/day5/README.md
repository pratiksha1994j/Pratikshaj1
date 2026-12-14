# Day 5: Production readiness and readout

Code: `src/main/java/com/clearledger/labs/day5/`. Nothing to fix today: these are the tools your squad
uses to measure, gate and present what you built on Days 2 to 4.

| Order | Lab | Who | Run | File |
|---|---|---|---|---|
| 1 | 5.1 Observability, caching and batch | Everyone | `./lab run Observability` | [lab_5_1_observability.md](lab_5_1_observability.md) |
| 2 | 5.2 Evals as a CI gate | Everyone | `./lab run RunEvals --offline` then `./lab run CiGate` | [lab_5_2_ci_gate.md](lab_5_2_ci_gate.md) |
| 3 | 5.3 UI testing with Playwright MCP | Testers lead | Claude Code + Playwright MCP | [playwright_mcp_ui_test.md](playwright_mcp_ui_test.md) |

Files: `thresholds.json` (gate rules), `github_actions_eval_gate.yml` (workflow to copy),
`sample_logs/` (synthetic usage and trace logs for practice), `templates/` (go/no-go checklist, runbook,
readout).

Offline tests for today's tools: `./lab test Day5ToolsTest` (7, all pass).
