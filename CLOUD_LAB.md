# Cloud lab (GitHub Codespaces)

You need only a browser and a GitHub account. Java 21, Maven, Python (for the bank simulator),
Node and Claude Code are all set up for you in the cloud.

## One time, before Day 1 (about 10 minutes)

| Step | Where | What to do |
|---|---|---|
| 1 | Your email or github.com/notifications | Accept the invitation to the lab repository from your trainer |
| 2 | The lab repository page | Click **Use this template**, then **Create a new repository**. Owner: you. Visibility: **Private**. Click **Create repository** |
| 3 | github.com, your picture, **Settings**, **Codespaces** | Under **Secrets**, click **New secret**. Name: `ANTHROPIC_API_KEY`. Value: the key your trainer gave you. Repository access: your new repository. Click **Add secret** |
| 4 | Your new repository | Click the green **Code** button, the **Codespaces** tab, then **Create codespace on main** |
| 5 | The codespace (VS Code in your browser) | Wait 4 to 6 minutes the first time. If VS Code asks whether you trust the authors of the files, click **Trust Folder & Continue**. The terminal ends with `Cloud lab ready.` |
| 6 | Codespace terminal | Run `./lab check`. Every line should show OK |

Never paste the key into a file, a chat, a commit or a screenshot. The secret keeps it out of the repo.

## Every day

1. Open https://github.com/codespaces and click your codespace to resume it. Your files are kept.
2. The bank starts by itself. Check with `./bank status`; if it is not running, run `./bank start`.
3. To see the bank's staff page, open the **Ports** tab, find port 8800, click the globe icon and add `/ui` to the address.
4. Every day's lab files are already in your repo. Commit your work at the end of each day.
5. At the end of the day, close the tab. The codespace stops by itself after 30 minutes idle.

## Claude Code

Run `claude` in the terminal (or click the Claude icon in the side bar).

- With the `ANTHROPIC_API_KEY` secret set, Claude Code asks whether to use the key it found. Choose **Yes**.
- If your trainer gave you a Claude account instead, type `/login` and follow the link.
- `/status` shows how you are signed in. `/help` lists commands. Press `Esc` to stop Claude mid-answer.

## Squads (Day 3 onward)

The Squad Lead repeats step 2 to make the squad repository, then adds squad members under **Settings**,
**Collaborators**. Each member opens their own codespace on the squad repository (step 4) and works on a branch.

## Cost

On a free personal GitHub account, a 2-core codespace for this week fits inside GitHub's free monthly
allowance. Keep the default 2-core machine. Delete your codespaces after Friday at https://github.com/codespaces.

## If something goes wrong

| Problem | Fix |
|---|---|
| Page will not load on the office network | Your network may block GitHub Codespaces. Tell your trainer straight away |
| `./lab check` shows `--` for ANTHROPIC_API_KEY | Check step 3, then stop and restart the codespace so it picks up the secret |
| `./lab check` shows `--` for the bank | Run `./bank start`; if it fails, read `logs/bank.log` |
| `claude: command not found` | Run `npm install -g @anthropic-ai/claude-code`, then open a new terminal |
| Codespace build failed | Click **Rebuild** in the message, or run `bash .devcontainer/post-create.sh` |
| Maven is slow the first time | It downloads packages once (about a minute); later runs are fast |
