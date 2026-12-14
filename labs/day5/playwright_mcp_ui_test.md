# Lab 5.3: UI testing with Claude Code and Playwright MCP (Testers lead)

The bank simulator has a small staff screen, the **Dispute Desk**, at `http://127.0.0.1:8800/ui`. In this
lab Claude Code drives a real browser through the Playwright MCP server, explores the form, and writes a
repeatable JUnit test.

## Setup (once)

1. Start the bank: `./bank start`
2. In the repo root, add the Playwright MCP server to Claude Code:
   ```bash
   claude mcp add playwright -- npx @playwright/mcp@latest
   ```
3. Start Claude Code in the repo root: `claude`

## Step 1: exploratory test (15 minutes)

Paste this prompt into Claude Code:

```text
Use the Playwright MCP tools to open http://127.0.0.1:8800/ui.
Act as a tester of the Dispute Desk form. Submit:
1. a valid dispute: CUST-1001, TXN-5002, DUPL, amount 2499
2. the same dispute again
3. an amount of -500
4. an amount of 0
5. a category the policy does not have, by editing the request if the dropdown blocks it
6. an empty customer id
For each, record what the page showed and whether a dispute was created
(check GET http://127.0.0.1:8800/disputes?customer_id=CUST-1001).
Report the results as a table: case, expected per ClearLedger policy, actual, pass or fail.
Do not change any code.
```

## Step 2: turn findings into a regression test (20 minutes)

This step adds a test dependency, so agree it with your trainer first (in a client's repo, adding a
dependency is a change you ask for, not one you make).

```text
Add com.microsoft.playwright:playwright (test scope) to pom.xml. Then write
src/test/java/com/clearledger/ui/UiDisputeDeskTest.java, a JUnit 5 test that uses Playwright for Java
to repeat cases 1, 3 and 4 against the running app at http://127.0.0.1:8800/ui, with clear assertions.
Reset the bank first with BankServer.reset(). Tag the class @Tag("ui") so the normal build skips it.
```

Run it (the `ui` tag is excluded by default, so override the excluded tags):

```bash
./lab test UiDisputeDeskTest -DexcludedTestTags=live
```

The first run downloads a browser. If it cannot, install Chromium once with
`mvn -q exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"`.

## Step 3: findings

Log every failing case in your findings log (`labs/day4/findings_log_template.md`) with severity, the
layer that should stop it, and who owns the fix (your squad, or the bank's platform team who own
`clearledger/api.py`).

## What to discuss in the debrief

- Which findings would a unit test on `Tools.java` have caught, and which only the UI shows?
- The agent's tools refuse a negative amount. Does that make the API safe?
- What should Claude Code be allowed to do in this repo without asking? (See `CLAUDE.md`.)
