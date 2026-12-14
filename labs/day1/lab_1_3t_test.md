# Lab 1.3T: Test the client's current intake (Testers, 85 minutes)

**Goal:** turn `INTAKE_SPEC.md` into a test plan and JUnit acceptance tests with Claude Code, run them against
the bank's current intake (`LegacyDisputeIntake`), and log every defect you find.

Files: `labs/day1/test_plan.md` and `labs/day1/findings_log.md` (copy the templates), and
`src/test/java/com/clearledger/intake/IntakeAcceptanceTest.java` (2 tests given).
Run: `./lab test IntakeAcceptanceTest`

Test from the spec, not from the code. Reading the legacy code to design tests is how you miss its bugs.

## Part A: test plan (25 minutes)

1. `/clear`, then plan mode (`Shift+Tab`).
2. `Read @labs/day1/INTAKE_SPEC.md. Draft a test plan in the format of @labs/day1/test_plan_template.md: for each rule, the test conditions, boundary values and the expected result. Use transactions from data/bank/transactions.json where they fit. Do not read LegacyDisputeIntake.java.`
3. Review the plan as a tester: Are the boundaries there (day 120 and 121, 25,000 and 25,000.01, amount 0)? Every channel's limit? Statuses `open`, `under_review`, `closed`? Several failures at once?
4. Leave plan mode and ask Claude to save it as `labs/day1/test_plan.md`.

## Part B: automate (45 minutes)

1. `Turn test cases TC-01 to TC-05 from @labs/day1/test_plan.md into JUnit tests in IntakeAcceptanceTest, in the style of the two tests already there. Use IntakeFixtures for dates and test transactions. Then run ./lab test IntakeAcceptanceTest.`
2. Read each test before you accept it. Look for weak asserts: a test that only checks `accepted()` when the spec also fixes the route and the credit.
3. When a test fails, decide: is the test wrong or the intake wrong? Check the spec, not Claude's opinion.
4. Log each real defect in `findings_log.md`: rule, steps, expected, actual, severity.
5. Repeat for the next batch of test cases.

## Part C: report (15 minutes)

- `Summarise the failing tests as findings for the client, one line each, most serious first.`
- Check the summary against your own findings log. Fix anything Claude overstated.

Done early? Ask Claude to review your tests: `Which rules in INTAKE_SPEC.md have no test or only a weak one?`
