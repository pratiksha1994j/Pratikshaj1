# ClearLedger FDE Lab (Java)

Setup: [CLOUD_LAB.md](CLOUD_LAB.md) (browser only, GitHub Codespaces) or [SETUP.md](SETUP.md) (your own laptop).

Lab codebase for the **Synechron Forward Deployed Engineer program (Developers and Testers)**.

You are a squad of forward deployed engineers at **ClearLedger Bank** (a fictional bank). The bank
wants help with its card and payment dispute desk. Over five days you will learn Claude Code, build
with the Claude API, measure what you build, break it, fix it, and present a go or no-go
recommendation to the bank.

All data is synthetic. No real customer, card or bank appears anywhere.

## What is in the box

| Folder | What it is | Who owns it |
|---|---|---|
| `src/main/java/com/clearledger/fde/` | Shared helpers: Claude client with cost logging, bank client, tracing, setup check | Everyone |
| `src/main/java/com/clearledger/intake/` | Dispute intake. `LegacyDisputeIntake` is the bank's current code; `DisputeIntake` is what you build on Day 1 | Bank (legacy), your squad (new) |
| `src/main/java/com/clearledger/labs/` | Starter code for the Claude API labs (Day 2 on) | Your squad |
| `src/test/java/` | Smoke tests, plus lab test starters tagged `lab` | Everyone |
| `labs/day1` to `labs/day5` | Worksheets, specs and squad notes | Your squad |
| `clearledger/` | The bank simulator: a small Python service with customers, accounts, cards, transactions, disputes and a staff UI at `/ui` | Bank platform team (do not change) |
| `data/policies/` | Eight bank policies | The bank |
| `data/disputes/`, `data/golden/`, `data/redteam/`, `data/untrusted_docs/` | Labelled complaints, golden sets, attack prompts, third-party documents (Days 2 to 5) | The bank and your testers |

## Quick start

```bash
./bank start            # the bank simulator, port 8800
./lab check             # Java, bank, Claude Code, credentials
./lab test              # smoke tests, no API calls
claude                  # Claude Code
```

## Day 1 at a glance (Claude Code)

| Lab | Who | What | Run |
|---|---|---|---|
| 1.1 | Everyone | Explore the client codebase with Claude Code | `labs/day1/lab_1_1_explore.md` |
| 1.2 | Everyone | Discovery: policy to questions and acceptance criteria | `labs/day1/lab_1_2_discovery.md` |
| 1.3D | Developers | Build the new dispute intake, test first | `./lab test DisputeIntakeSpecTest` |
| 1.3T | Testers | Test plan and acceptance tests for the current intake | `./lab test IntakeAcceptanceTest` |
| 1.4 | Everyone | Swap: testers' tests against the developers' code; squad rules and a slash command | `./lab test IntakeAcceptanceTest -Dintake.impl=new` |

## Later days

| Day | Lab | Run |
|---|---|---|
| 2 | 2.1 First Claude API calls | `./lab run Lab21FirstCalls` |
| 2 | 2.2 Dispute classifier | `./lab run Lab22DisputeClassifier --all` |
| 2 | 2.3 Classifier metrics | `./lab run Lab23ClassifierMetrics` |
| 2 | 2.4 Policy assistant (RAG) | `./lab test RagTest` |
| 2 | 2.5 Retrieval metrics | `./lab run RetrievalMetrics --k 3` |
| 3 | 3.1 to 3.5 Evals, tools, agent | `./lab test ToolsTest`, `./lab run Agent` |
| 4 | 4.1 to 4.4 MCP, red team, guardrails | `./lab test McpToolsTest`, `./lab run RedteamRunner` |
| 5 | 5.1 to 5.3 Observability, CI gate, UI testing | `./lab run Observability`, `./lab run CiGate` |

Each day's steps are in `labs/dayN/README.md`.

## Stack

Java 21, Maven, JUnit 5, the official Anthropic Java SDK (`com.anthropic:anthropic-java`). The MCP lab
uses the official MCP Java SDK. The bank simulator stays in Python because it plays the client's system:
you only talk to it over HTTP.
