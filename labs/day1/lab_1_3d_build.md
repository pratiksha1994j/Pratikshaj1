# Lab 1.3D: Build the new dispute intake, test first (Developers, 85 minutes)

**Goal:** build `DisputeIntake` from `INTAKE_SPEC.md` with Claude Code, one rule at a time, with a failing test before every change.

Files: `src/main/java/com/clearledger/intake/DisputeIntake.java` (starter) and
`src/test/java/com/clearledger/intake/DisputeIntakeSpecTest.java` (2 tests given).
Run: `./lab test DisputeIntakeSpecTest`

## Part A: plan (15 minutes)

1. `/clear`, then switch to plan mode (`Shift+Tab`).
2. Prompt:
   `Read @labs/day1/INTAKE_SPEC.md, @src/main/java/com/clearledger/intake/DisputeIntake.java and @src/test/java/com/clearledger/intake/DisputeIntakeSpecTest.java. Plan how to build DisputeIntake test first, one rule at a time. List the tests you would add for each rule, including boundaries. Do not write code yet.`
3. Read the plan. Push back on anything missing (the day-120 boundary? India time? `under_review`?). When it is right, accept it and leave plan mode.

## Part B: red, green, review (60 minutes)

For each rule, in this order: R1 and R2, R3 and R4, R5, R7, R6, R8, R9.

1. `Add the tests for R3 and R4 to DisputeIntakeSpecTest. Only the tests. Then run ./lab test DisputeIntakeSpecTest and show me they fail for the right reason.`
2. Read the test diff before you accept it. Does each test match the spec exactly?
3. `Now make those tests pass with the smallest change to DisputeIntake. Run the tests again.`
4. Read the code diff. If you do not understand a line, ask: `Why this line?`
5. Commit when green: `!git add -A && git commit -m "R3, R4: amount checks"` (or ask Claude to commit).

Watch out for: `LocalDate.now()` without the clock, counting days in UTC, `<` where the spec says "up to and including", and Claude editing tests to make them pass. If it does, say so and ask it to undo.

## Part C: check (10 minutes)

- `./lab test DisputeIntakeSpecTest`: all green.
- `./lab run IntakeCli CUST-1001 TXN-5003 ATM_FAIL 10000 -Dintake.impl=new`: out of time, Operations Manager, no credit.
- Ask: `Review DisputeIntake against INTAKE_SPEC.md rule by rule. Anything missing or wrong?`

Done early? Ask Claude to add a parameterised test for every channel's time limit, then compare with your own.
