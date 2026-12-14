# Lab 1.2: Discovery with Claude Code (pairs, 40 minutes)

**Situation:** ClearLedger wants a new dispute intake that follows its Dispute Resolution Policy (DRP-2026).
Before anyone writes code, an FDE turns the policy into questions for the client and acceptance criteria
the client can sign. Work in pairs: one Developer and one Tester if you can.

Use plan mode for this lab (`Shift+Tab` until the bottom line says plan mode). Claude can read but not change files.

## Steps

1. Read the policy with Claude:
   `Read @data/policies/01_dispute_resolution_policy.md. List every rule that decides whether a dispute can be raised, who approves it, and whether the customer gets provisional credit. Quote the section for each.`
2. Compare with the client's current code:
   `Compare that list with @src/main/java/com/clearledger/intake/LegacyDisputeIntake.java. Where does the code follow the policy, where does it not, and where is the policy unclear? Do not change any files.`
3. Find the ambiguities. Ask Claude for questions, then cut them down yourself:
   `Write the questions an engineer must ask the bank before building this. Only questions whose answer changes the code. Number them.`
4. Look at real data:
   `Using data/bank/transactions.json, which channels exist, and how many days old is each transaction on 14 Dec 2026?`
5. Copy `discovery_template.md` to `discovery_notes.md` and fill it in. You may ask Claude to draft it, but every line must be something you agree with.

## What good looks like

- 5 to 8 questions, each tied to a policy section, each one that changes the build.
- Acceptance criteria written as examples ("Given TXN-5003, an ATM failure 39 days old, then ...").
- Nothing invented: if the policy does not say it, it is a question, not a rule.

At 12:30 the trainer plays the client and answers the questions. The answers are in `INTAKE_SPEC.md`.
