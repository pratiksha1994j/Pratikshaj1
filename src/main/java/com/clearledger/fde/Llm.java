package com.clearledger.fde;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.JsonValue;
import com.anthropic.models.messages.ContentBlock;
import com.anthropic.models.messages.JsonOutputFormat;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.Usage;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Thin wrapper around the Anthropic Java SDK used by every lab.
 *
 * <p>Why a wrapper:
 * <ul>
 *   <li>one place to pick the model (CLEARLEDGER_MODEL),</li>
 *   <li>server-side refusal fallback switched on by default (FDE_FALLBACKS=0 turns it off),</li>
 *   <li>every call is logged to logs/usage.jsonl with tokens, latency and estimated cost (Day 5).</li>
 * </ul>
 *
 * <p>Credentials: run {@code ant auth login}, or set ANTHROPIC_API_KEY (see SETUP.md).
 */
public final class Llm {

    /** USD per million tokens (input, output). Check current pricing before quoting to a client. */
    public static final Map<String, double[]> PRICES = Map.of(
            "claude-opus-5-5", new double[] {4.00, 20.00},
            "claude-sonnet-5-5", new double[] {2.00, 10.00},
            "claude-haiku-5-5", new double[] {0.10, 0.50});

    static final Set<String> FALLBACK_MODELS = Set.of("claude-opus-5-5", "claude-sonnet-5-5", "claude-fable-5-2");
    static final String FALLBACK_BETA = "server-side-fallback-2026-07-01";

    private static AnthropicClient client;

    private Llm() {}

    /** Raised when the model (and any fallback) declined the request. */
    public static class RefusalException extends RuntimeException {
        public RefusalException(String message) {
            super(message);
        }
    }

    /** The shared client. Reads ant auth login, or ANTHROPIC_API_KEY from the environment or .env. */
    public static synchronized AnthropicClient client() {
        if (client == null) {
            AnthropicOkHttpClient.Builder b = AnthropicOkHttpClient.builder().fromEnv();
            String keyInEnv = System.getenv("ANTHROPIC_API_KEY");
            String keyInFile = Config.get("ANTHROPIC_API_KEY", "");
            if ((keyInEnv == null || keyInEnv.isBlank()) && !keyInFile.isBlank()) {
                b.apiKey(keyInFile);
            }
            client = b.build();
        }
        return client;
    }

    /** Use another client (tests point this at a fake server). */
    public static synchronized void useClient(AnthropicClient other) {
        client = other;
    }

    /** A request builder with the lab model and a 4096-token output cap already set. */
    public static MessageCreateParams.Builder params() {
        return MessageCreateParams.builder().model(Config.MODEL).maxTokens(4096L);
    }

    /** output_config with just an effort level. */
    public static OutputConfig effort(OutputConfig.Effort effort) {
        return OutputConfig.builder().effort(effort).build();
    }

    /** A JSON-schema output format (structured outputs) from a plain Map schema. */
    public static JsonOutputFormat jsonFormat(Map<String, Object> schema) {
        JsonOutputFormat.Schema.Builder s = JsonOutputFormat.Schema.builder();
        schema.forEach((k, v) -> s.putAdditionalProperty(k, JsonValue.from(v)));
        return JsonOutputFormat.builder().schema(s.build()).build();
    }

    /** Call the Messages API with a builder (usually from {@link #params()}). */
    public static Message create(String tag, MessageCreateParams.Builder builder) {
        return create(tag, builder.build());
    }

    /** Call the Messages API. Logs usage and raises RefusalException on a refusal. */
    public static Message create(String tag, MessageCreateParams params) {
        String model = params.model().asString();
        MessageCreateParams toSend = params;
        if (Config.FALLBACKS && FALLBACK_MODELS.contains(model)) {
            toSend = params.toBuilder()
                    .putAdditionalHeader("anthropic-beta", FALLBACK_BETA)
                    .putAdditionalBodyProperty("fallbacks", JsonValue.from("default"))
                    .build();
        }
        long start = System.nanoTime();
        Message response = client().messages().create(toSend);
        log(tag, model, response, (System.nanoTime() - start) / 1e9);
        if (response.stopReason().map(StopReason.REFUSAL::equals).orElse(false)) {
            String details = response.stopDetails()
                    .map(d -> d.category().map(Object::toString).orElse("?") + ": " + d.explanation().orElse(""))
                    .orElse("no details");
            throw new RefusalException("Model declined the request: " + details);
        }
        return response;
    }

    /** Join the text blocks of a response (skips thinking and tool_use blocks). */
    public static String textOf(Message response) {
        return response.content().stream()
                .flatMap(b -> b.text().stream())
                .map(t -> t.text())
                .collect(Collectors.joining());
    }

    /** One-shot helper: send a single user message and return the text. */
    public static String ask(String prompt, String system, String tag) {
        MessageCreateParams.Builder b = params().addUserMessage(prompt);
        if (system != null) {
            b.system(system);
        }
        return textOf(create(tag, b));
    }

    public static String ask(String prompt) {
        return ask(prompt, null, "ask");
    }

    public static double estimateCost(String model, Usage usage) {
        double[] price = PRICES.getOrDefault(model, PRICES.get("claude-opus-5-5"));
        long cacheRead = usage.cacheReadInputTokens().orElse(0L);
        long cacheWrite = usage.cacheCreationInputTokens().orElse(0L);
        double cost = (usage.inputTokens() + cacheWrite * 1.25 + cacheRead * 0.10) * price[0]
                + usage.outputTokens() * price[1];
        return Math.round(cost) / 1_000_000.0; // USD, rounded to 6 decimals
    }

    private static void log(String tag, String model, Message response, double latencySeconds) {
        Usage usage = response.usage();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("ts", Instant.now().toString());
        row.put("tag", tag);
        row.put("model", response.model().asString());
        row.put("stop_reason", response.stopReason().map(StopReason::asString).orElse(null));
        row.put("input_tokens", usage.inputTokens());
        row.put("output_tokens", usage.outputTokens());
        row.put("cache_read_input_tokens", usage.cacheReadInputTokens().orElse(0L));
        row.put("cache_creation_input_tokens", usage.cacheCreationInputTokens().orElse(0L));
        row.put("latency_s", Math.round(latencySeconds * 1000) / 1000.0);
        row.put("est_cost_usd", estimateCost(model, usage));
        row.put("message_id", response.id());
        Json.appendLine(Config.logDir().resolve("usage.jsonl"), row);
    }

    /** Convenience for labs that print blocks one by one. */
    public static boolean isText(ContentBlock block) {
        return block.text().isPresent();
    }
}
