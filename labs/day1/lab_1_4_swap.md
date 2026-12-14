# Lab 1.4: Swap and harden (everyone, 60 minutes)

**Goal:** the testers' tests meet the developers' code, everyone reviews AI-written work, and the squad teaches
Claude Code its rules so tomorrow's sessions start smarter.

## Part A: swap (20 minutes, Developer and Tester pairs)

1. The Developer pushes their branch; the Tester pulls it (or pair on one screen in the Developer's codespace).
2. Run the testers' acceptance tests against the developers' intake:
   `./lab test IntakeAcceptanceTest -Dintake.impl=new`
3. Every failure is either a bug in the new intake or a test that does not match the spec. Decide together, with the spec open.
4. Developers fix code test first; testers fix tests. Run again until green.

## Part B: review AI-written code and tests (20 minutes)

1. Developers: `Review IntakeAcceptanceTest as a senior tester. Which tests are weak, duplicated or not traceable to a rule?`
2. Testers: `Review DisputeIntake as a senior Java developer. Any rule from INTAKE_SPEC.md missing, any boundary wrong, anything not using the injected Clock?`
3. Write what you agreed with, and what Claude got wrong, in `labs/day1/review_notes.md`.

## Part C: teach Claude Code your rules (20 minutes)

1. Add two or three rules to the **Squad rules** section of `CLAUDE.md`, for example "Never change a test to make it pass without asking" or "Name tests after the spec rule".
   Quick way: start a message with `#` to add a line to memory.
2. Make a project slash command. Create `.claude/commands/spec-check.md`:
   ```markdown
   Check $ARGUMENTS against labs/day1/INTAKE_SPEC.md rule by rule.
   For each rule R1 to R9 say: covered, partly covered or missing, with the file and line.
   Do not change any files.
   ```
3. Restart Claude Code (`/exit`, then `claude`) and run `/spec-check DisputeIntake and its tests`.
4. Commit `CLAUDE.md` and `.claude/commands/` so your whole squad shares them.

## End of day checkpoint

- Developers: `./lab test DisputeIntakeSpecTest` green.
- Testers: findings log with every defect in the legacy intake, each tied to a rule.
- Everyone: one squad rule in `CLAUDE.md` and one slash command committed.
