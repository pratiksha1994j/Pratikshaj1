#!/usr/bin/env bash
# Day 5 (Lab 5.3): browser for Playwright MCP. About 3 minutes.
set -euo pipefail
cd "$(dirname "$0")/.."
npx -y playwright@latest install --with-deps chromium
# The cloud lab has no screen, so Playwright MCP runs headless.
claude mcp add playwright -- npx -y @playwright/mcp@latest --headless
echo "Playwright ready. Make sure the bank is running: ./bank status"
