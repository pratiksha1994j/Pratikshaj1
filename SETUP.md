# Setup on your own laptop

The cloud lab ([CLOUD_LAB.md](CLOUD_LAB.md)) needs nothing installed and is the recommended route.
Use this page only if you must work locally.

## You need

| Tool | Version | Check |
|---|---|---|
| Java (JDK) | 21 or newer | `java -version` |
| Maven | 3.9 or newer | `mvn -version` |
| Python | 3.11 or newer (only for the bank simulator) | `python3 --version` |
| Node.js | 20 or newer (for Claude Code) | `node --version` |
| Git and Bash | any recent | Windows: use Git Bash or WSL |

## Steps

```bash
git clone <your copy of the lab repository>
cd clearledger-fde-lab
chmod +x lab bank
python3 -m pip install -r bank-requirements.txt
npm install -g @anthropic-ai/claude-code
cp .env.example .env
./bank start
./lab check
./lab test
```

## Credentials

- **Claude Code:** run `claude`. Sign in with the Claude account your trainer gives you, or use the API key.
- **Claude API labs (Day 2 on):** run `ant auth login` (no key in files), or set `ANTHROPIC_API_KEY` in your shell or in `.env`.

Never commit `.env`, and never paste a key into a chat or a screenshot.

## Corporate network notes

- Maven behind a proxy: add a `<proxy>` to `~/.m2/settings.xml`, or ask IT for the Maven mirror.
- npm behind a proxy: `npm config set proxy http://proxy:port` and `https-proxy`.
- If Claude Code cannot reach the API, ask IT to allow `api.anthropic.com` and `claude.ai`.
