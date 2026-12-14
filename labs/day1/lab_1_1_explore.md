# Lab 1.1: Explore the client codebase with Claude Code (everyone, 35 minutes)

**Goal:** get from "never used Claude Code" to "I can find my way round an unfamiliar Java repo with it".
You will not change any code in this lab.

## Part A: start Claude Code (5 minutes)

1. In the codespace terminal: `./lab check`. All lines should show OK.
2. Start Claude Code: `claude`
3. Claude Code asks a few first-run questions. The highlighted answer is not always the one you want, so use the arrow keys:
   - Text style: press Enter.
   - "Do you want to use this API key?" The highlight is on **No**. Press the Up arrow to **Yes**, then Enter.
   - Security notes: press Enter.
   - Terminal setup: either answer is fine.
   - "Is this a project you trust?" The highlight is on **No, exit**. Press the Down arrow to **Yes, I trust this folder**, then Enter.
   The bottom line should then say **manual mode on**.
4. Type `/status` and press Enter. Check the model and how you are signed in.
5. Type `/help` and skim the list. Press `Esc` to close it.

## Part B: ask about the repo (15 minutes)

Type each prompt, read the answer, and check at least one claim yourself by opening the file.

1. `What is this project, and what are the main folders for? Keep it to ten lines.`
2. `How do I build it and run the tests? Do not run anything yet.`
3. `Explain what @src/main/java/com/clearledger/intake/LegacyDisputeIntake.java does, rule by rule, in plain English.`
4. `Which Java classes call the bank simulator, and how? Show me the file and line.`
5. `Run the standard tests and tell me what passed.`
   Claude asks permission before it runs a command it has not been allowed. Read the command, then allow it once.
6. `What does the bank simulator return for transaction TXN-5003? Use ./lab run IntakeCli or the bank client, not curl.`

Tip: `@` followed by a path attaches a file. Start typing and press Tab to complete it.

## Part C: the controls that matter (15 minutes)

| Try this | What it shows |
|---|---|
| Open `CLAUDE.md` in the editor | The project memory Claude Code reads at the start of every session |
| `/memory` | Where memory files live; you can edit them from here |
| `Shift+Tab` (press it a few times, watch the bottom line) | Permission modes: manual (asks first, our starting mode), accept edits, plan mode, auto (Claude decides which commands are safe to run without asking) |
| Open `.claude/settings.json` | What the team has allowed and denied (try asking Claude to read `.env`) |
| `/context` | How much of the context window this session uses |
| `!git status` | A `!` line runs a shell command yourself, and Claude sees the output |
| `Esc` while Claude is answering | Stops it. `Esc` twice lets you go back to an earlier message |
| `/clear` | Starts a fresh conversation (do this between unrelated tasks) |

## Check yourself

Write one line each in the Zoom chat when asked:
1. Which rule in the legacy intake surprised you?
2. One command Claude asked permission for, and why it had to ask.
