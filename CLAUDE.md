# CLAUDE.md: ClearLedger FDE lab (Java)

Context for Claude Code in this repo. Keep it short; squads add their own rules below.

## What this is
Training codebase for a Forward Deployed Engineer (FDE) program. You are engineers placed
at ClearLedger Bank (fictional). All data is synthetic.

- `src/main/java/com/clearledger/fde/`: shared helpers (Config, Llm for Claude API calls with cost logging, BankClient, Tracing).
- `src/main/java/com/clearledger/intake/`: dispute intake (Day 1). `LegacyDisputeIntake` is the CLIENT'S code; `DisputeIntake` is ours.
- `src/main/java/com/clearledger/labs/dayN/`: lab starters.
- `clearledger/`: the bank simulator, a small Python service owned by the bank's platform team. Do not change it.
- `data/`: bank seed data, policies, golden sets. Owned by the bank. Do not change it.
- `labs/dayN/`: worksheets, specs and squad notes.

## Commands
- Build: `./lab build`
- Standard tests (no API calls): `./lab test`
- One test class, lab exercises included: `./lab test DisputeIntakeSpecTest`
- Same tests against the new intake: `./lab test IntakeAcceptanceTest -Dintake.impl=new`
- Run a class: `./lab run IntakeCli CUST-1001 TXN-5001 DUPL 2499`
- Bank simulator: `./bank start`, `./bank status`, `./bank reset` (http://127.0.0.1:8800, UI at /ui)

## Stack
Java 21, Maven, JUnit 5 (Jupiter, params), Jackson, the official Anthropic Java SDK.
Do not add dependencies without asking.

## Rules for changes
- Spec first: the source of truth for intake is `labs/day1/INTAKE_SPEC.md`. Quote the rule number (R1 to R9) in test names.
- Write or update a failing test first, then the smallest change that makes it pass.
- Never edit `LegacyDisputeIntake.java`: report its defects in `labs/day1/findings_log.md` instead.
- Use records and plain Java. Inject `Clock`; never call `LocalDate.now()` without a clock.
- Never put a full card number, phone number or API key in code, tests, logs or prompts.
- Every Claude API call goes through `com.clearledger.fde.Llm` so cost is logged.
- Ask before running anything tagged `live` (it costs money).
- Explain what you changed and why in plain words after each change.

## Squad rules
<!-- Lab 1.4: add rules you want Claude Code to follow here. -->
