#!/usr/bin/env bash
# Runs once when the cloud lab is created. Safe to run again.
set -euo pipefail
cd "$(dirname "$0")/.."

echo "== 1/5 Bank simulator (Python packages)"
python3 -m pip install --quiet --upgrade pip
python3 -m pip install --quiet --no-warn-script-location -r bank-requirements.txt

echo "== 2/5 Claude Code"
npm install -g @anthropic-ai/claude-code --silent --no-fund --no-audit

echo "== 3/5 Local settings"
if [ ! -f .env ]; then
  cp .env.example .env
  echo "Created .env from .env.example"
fi
mkdir -p logs results
chmod +x lab bank .devcontainer/*.sh
git config core.fileMode false 2>/dev/null || true

echo "== 4/5 Java build (downloads Maven packages the first time)"
mvn -q -B -ntp -DskipTests compile test-compile

echo "== 5/5 Setup check (no API call)"
./bank start || true
./lab check || true

cat <<'MSG'

Cloud lab ready.
  Check again:     ./lab check
  Bank:            ./bank status   (port 8800; open /ui from the Ports tab)
  Tests:           ./lab test
  Claude Code:     claude
MSG
