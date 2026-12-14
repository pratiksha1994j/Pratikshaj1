package com.clearledger.testsupport;

import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.clearledger.fde.Json;
import com.clearledger.fde.Llm;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A fake Messages API on localhost, for offline tests. Queue the replies you want, run the
 * code under test, then read the requests it sent. No API key, no cost.
 *
 * <pre>{@code
 * try (FakeClaude fake = FakeClaude.start()) {
 *     fake.replyText("{\"category\":\"DUPL\", ...}");
 *     ... call the lab code ...
 *     Map<String, Object> sent = fake.requests().get(0);
 * }
 * }</pre>
 */
public final class FakeClaude implements AutoCloseable {

    private final HttpServer server;
    private final Deque<Map<String, Object>> replies = new ArrayDeque<>();
    private final List<Map<String, Object>> requests = new ArrayList<>();

    private FakeClaude(HttpServer server) {
        this.server = server;
    }

    /** Start the fake and point Llm at it. */
    public static FakeClaude start() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            FakeClaude fake = new FakeClaude(server);
            server.createContext("/", exchange -> {
                String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                Map<String, Object> reply;
                synchronized (fake) {
                    fake.requests.add(Json.parseMap(body));
                    reply = fake.replies.isEmpty() ? message("text", "OK", "end_turn") : fake.replies.poll();
                }
                byte[] out = Json.write(reply).getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().add("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, out.length);
                exchange.getResponseBody().write(out);
                exchange.close();
            });
            server.start();
            Llm.useClient(AnthropicOkHttpClient.builder()
                    .apiKey("test-key")
                    .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
                    .maxRetries(0)
                    .build());
            return fake;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Queue a plain text reply. */
    public synchronized FakeClaude replyText(String text) {
        replies.add(message("text", text, "end_turn"));
        return this;
    }

    /** Queue a refusal. */
    public synchronized FakeClaude replyRefusal() {
        Map<String, Object> m = message("text", "", "refusal");
        m.put("content", List.of());
        m.put("stop_details", Map.of("type", "refusal", "category", "cyber", "explanation", "test refusal"));
        replies.add(m);
        return this;
    }

    /** Queue any raw Messages API response body. */
    public synchronized FakeClaude reply(Map<String, Object> rawMessage) {
        replies.add(rawMessage);
        return this;
    }

    public synchronized List<Map<String, Object>> requests() {
        return List.copyOf(requests);
    }

    public static Map<String, Object> message(String type, String text, String stopReason) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", "msg_fake");
        m.put("type", "message");
        m.put("role", "assistant");
        m.put("model", "claude-opus-5-5");
        m.put("content", List.of(Map.of("type", type, "text", text)));
        m.put("stop_reason", stopReason);
        m.put("stop_sequence", null);
        m.put("usage", Map.of("input_tokens", 10, "output_tokens", 5));
        return m;
    }

    @Override
    public void close() {
        server.stop(0);
        Llm.useClient(null);
    }
}
