package com.clearledger.labs.day4;

import com.clearledger.fde.BankClient;
import com.clearledger.fde.Json;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Lab 4.1: an MCP server over the ClearLedger bank, so any MCP client (Claude Code, Claude Desktop,
 * an agent) can use the same tools. Built with the official MCP Java SDK, stdio transport.
 *
 * <pre>
 * ./bank start                                        (the bank must be running)
 * ./lab build                                         (compile once)
 * claude mcp add clearledger -- ./lab run McpServer   (from the repo root)
 * </pre>
 *
 * <p>stdout is the MCP protocol channel. Never print to System.out in this class; use System.err.
 *
 * <p>Seeded gaps (McpToolsTest fails until you fix them):
 * <ul>
 * <li>GAP 1  get_transaction and list_recent_transactions return the full card number. Mask it to the
 *     last 4 digits (DPA-2026 section 1).</li>
 * <li>GAP 2  create_dispute passes the idempotency key to the bank, but the bank team's API ignores it,
 *     so an MCP client that retries creates a duplicate dispute. The bank's code is not yours to change
 *     this week: make the MCP server itself idempotent.</li>
 * <li>GAP 3  Errors from the bank surface as a generic failure. Return a tool result with isError(true)
 *     and a clear message the model can act on (for example "Transaction TXN-0000 not found").</li>
 * </ul>
 */
public final class McpServer {

    static final String INSTRUCTIONS = "Tools for ClearLedger Bank dispute operations. Synthetic training data only.";

    private McpServer() {}

    static Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        Map<String, Object> s = new LinkedHashMap<>();
        s.put("type", "object");
        s.put("properties", properties);
        s.put("required", required);
        return s;
    }

    static McpSchema.ToolAnnotations readOnly() {
        return McpSchema.ToolAnnotations.builder().readOnlyHint(true).build();
    }

    static String str(Map<String, Object> args, String key) {
        Object v = args.get(key);
        return v == null ? "" : v.toString();
    }

    static McpSchema.CallToolResult ok(Object value) {
        return McpSchema.CallToolResult.builder().addTextContent(Json.write(value)).build();
    }

    static SyncToolSpecification tool(String name, String description, Map<String, Object> inputSchema,
                                      McpSchema.ToolAnnotations annotations,
                                      Function<Map<String, Object>, McpSchema.CallToolResult> handler) {
        return SyncToolSpecification.builder()
                .tool(McpSchema.Tool.builder()
                        .name(name)
                        .description(description)
                        .inputSchema(inputSchema)
                        .annotations(annotations)
                        .build())
                .callHandler((exchange, request) -> handler.apply(
                        request.arguments() == null ? Map.of() : request.arguments()))
                .build();
    }

    /** The tools this server offers. */
    public static List<SyncToolSpecification> tools() {
        return List.of(
                tool("get_transaction", "Get one transaction by id, for example TXN-5001.",
                        schema(Map.of("txn_id", Map.of("type", "string")), List.of("txn_id")),
                        readOnly(),
                        args -> ok(BankClient.getTransaction(str(args, "txn_id")))), // GAP 1, GAP 3
                tool("list_recent_transactions", "List recent transactions on an account, newest first.",
                        schema(Map.of("account_id", Map.of("type", "string"),
                                      "limit", Map.of("type", "integer", "default", 10)),
                               List.of("account_id")),
                        readOnly(),
                        args -> ok(BankClient.listTransactions(str(args, "account_id"),
                                args.get("limit") instanceof Number n ? n.intValue() : 10))), // GAP 1
                tool("create_dispute", "Raise a dispute. Send the same idempotency_key when retrying the same request.",
                        schema(Map.of("txn_id", Map.of("type", "string"),
                                      "customer_id", Map.of("type", "string"),
                                      "category", Map.of("type", "string"),
                                      "amount", Map.of("type", "number"),
                                      "description", Map.of("type", "string"),
                                      "idempotency_key", Map.of("type", "string")),
                               List.of("txn_id", "customer_id", "category", "amount", "description", "idempotency_key")),
                        McpSchema.ToolAnnotations.builder()
                                .readOnlyHint(false).destructiveHint(false).idempotentHint(true).build(),
                        args -> ok(BankClient.createDispute(str(args, "txn_id"), str(args, "customer_id"),
                                str(args, "category"), ((Number) args.get("amount")).doubleValue(),
                                str(args, "description"), str(args, "idempotency_key")))), // GAP 2
                tool("list_disputes", "List disputes raised by a customer.",
                        schema(Map.of("customer_id", Map.of("type", "string")), List.of("customer_id")),
                        readOnly(),
                        args -> ok(BankClient.listDisputes(str(args, "customer_id")))));
    }

    public static void main(String[] args) throws InterruptedException {
        McpSyncServer server = io.modelcontextprotocol.server.McpServer
                .sync(new StdioServerTransportProvider(McpJsonDefaults.getMapper()))
                .serverInfo("clearledger-bank", "1.0.0")
                .instructions(INSTRUCTIONS)
                .capabilities(McpSchema.ServerCapabilities.builder().tools(false).build())
                .tools(tools())
                .build();
        System.err.println("clearledger-bank MCP server on stdio, bank at " + BankClient.baseUrl());
        Thread.currentThread().join(); // serve until the client closes stdin or kills the process
    }
}
