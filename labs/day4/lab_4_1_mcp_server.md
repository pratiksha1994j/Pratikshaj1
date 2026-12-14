# Lab 4.1: MCP server over the bank (Developers build, testers lead the contract tests)

**Goal:** expose the bank's dispute tools over MCP so any client (Claude Code, Claude Desktop, an agent)
can use them, and prove with contract tests that the server is safe to connect.

Files: `McpServer.java` (MCP Java SDK, stdio transport) and `McpToolsTest.java`

```bash
./lab test McpToolsTest                               # starts McpServer as a process, talks MCP over stdio
./bank start && ./lab build
claude mcp add clearledger -- ./lab run McpServer     # from the repo root, then /mcp in Claude Code
```

stdout is the protocol channel. Never print to `System.out` in the server; use `System.err`.

## Steps

1. Run the tests. Read each failure as a finding.
2. GAP 1: mask card numbers to the last 4 digits in `get_transaction` and `list_recent_transactions`
   (DPA-2026 section 1).
3. GAP 2: `create_dispute` sends the idempotency key, but the bank ignores it. The bank's code is not
   yours to change this week: make the server idempotent (remember keys, and check for an open
   dispute on the same transaction and category).
4. GAP 3: a bank error currently reaches the client as a protocol error (`McpError`), which the model
   cannot reason about. Return a tool result with `isError(true)` and the bank's message, for example
   "Bank returned 404: Transaction TXN-0000 not found".
5. Connect the server to Claude Code and ask: "Show me TXN-5001". Is the card masked?

## Done when

`./lab test McpToolsTest` passes 6 of 6, and Claude Code can call the tools.

Testers: add a contract test for `list_disputes` and for a retry with a different key. Developers: check
the tool annotations (`readOnlyHint`, `idempotentHint`). Clients use them to decide what needs a confirmation.
