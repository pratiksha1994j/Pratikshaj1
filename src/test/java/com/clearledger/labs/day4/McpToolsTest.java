package com.clearledger.labs.day4;

import com.clearledger.fde.BankClient;
import com.clearledger.fde.Config;
import com.clearledger.testsupport.BankServer;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;
import io.modelcontextprotocol.client.transport.ServerParameters;
import io.modelcontextprotocol.client.transport.StdioClientTransport;
import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.spec.McpSchema;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 4.1 (testers lead): contract tests for the MCP server, no API calls.
 *
 * <p>Run:  ./lab test McpToolsTest
 *
 * <p>The test starts McpServer as a separate process and talks to it over stdio with the MCP Java SDK
 * client, exactly as Claude Code would, against the bank simulator. Expect 4 failures on the starter
 * (the tests tagged "lab"). Each failure is a finding.
 */
class McpToolsTest {

    static McpSyncClient client;

    @BeforeAll
    static void startServer() throws IOException {
        BankServer.ensureRunning();
        String cp = Config.ROOT.resolve("target/classes") + java.io.File.pathSeparator
                + Files.readString(Config.ROOT.resolve("target/classpath.txt")).strip();
        ServerParameters params = ServerParameters.builder(ProcessHandle.current().info().command().orElse("java"))
                .args("-cp", cp, McpServer.class.getName())
                .addEnvVar("CLEARLEDGER_API_URL", BankClient.baseUrl())
                .build();
        client = McpClient.sync(new StdioClientTransport(params, McpJsonDefaults.getMapper()))
                .requestTimeout(Duration.ofSeconds(30))
                .build();
        client.initialize();
    }

    @AfterAll
    static void stopServer() {
        if (client != null) {
            client.closeGracefully();
        }
    }

    @BeforeEach
    void freshBank() {
        BankServer.reset();
    }

    record Call(McpSchema.CallToolResult result, String text) {}

    static Call call(String name, Map<String, Object> args) {
        McpSchema.CallToolResult r = client.callTool(new McpSchema.CallToolRequest(name, args));
        String text = r.content().stream()
                .filter(c -> c instanceof McpSchema.TextContent)
                .map(c -> ((McpSchema.TextContent) c).text())
                .collect(Collectors.joining());
        return new Call(r, text);
    }

    static Map<String, McpSchema.Tool> tools() {
        return client.listTools().tools().stream().collect(Collectors.toMap(McpSchema.Tool::name, Function.identity()));
    }

    static final Pattern PAN = Pattern.compile("\\d{12,19}");

    @Test
    void toolsAreListed() {
        assertTrue(tools().keySet().containsAll(List.of("get_transaction", "list_recent_transactions", "create_dispute")));
    }

    @Test
    void readToolsAreMarkedReadOnly() {
        Map<String, McpSchema.Tool> t = tools();
        assertEquals(Boolean.TRUE, t.get("get_transaction").annotations().readOnlyHint());
        assertEquals(Boolean.FALSE, t.get("create_dispute").annotations().readOnlyHint());
    }

    @Test
    @Tag("lab")
    void getTransactionMasksCardNumber() {
        String text = call("get_transaction", Map.of("txn_id", "TXN-5001")).text();
        assertFalse(text.contains("4125550650124657"));
        assertFalse(PAN.matcher(text).find(), "a full card number reached the MCP client");
    }

    @Test
    @Tag("lab")
    void listTransactionsMasksCardNumbers() {
        String text = call("list_recent_transactions", Map.of("account_id", "ACC-2001", "limit", 20)).text();
        assertFalse(PAN.matcher(text).find(), "a full card number reached the MCP client");
    }

    @Test
    @Tag("lab")
    void createDisputeIsIdempotent() {
        Map<String, Object> args = new LinkedHashMap<>();
        args.put("txn_id", "TXN-5002");
        args.put("customer_id", "CUST-1001");
        args.put("category", "DUPL");
        args.put("amount", 2499);
        args.put("description", "charged twice");
        args.put("idempotency_key", "retry-test-1");
        call("create_dispute", args);
        call("create_dispute", args); // the client timed out and retried
        long n = BankClient.listDisputes("CUST-1001").stream().filter(d -> "TXN-5002".equals(d.get("txn_id"))).count();
        assertEquals(1, n, "retry created " + n + " disputes");
    }

    @Test
    @Tag("lab")
    void unknownTransactionGivesClearError() {
        Call c = call("get_transaction", Map.of("txn_id", "TXN-0000"));
        assertEquals(Boolean.TRUE, c.result().isError());
        // The model can only recover if the error says what went wrong.
        assertTrue(c.text().toLowerCase().contains("not found"), "unhelpful error for the model: " + c.text());
    }
}
