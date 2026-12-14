package com.clearledger.fde;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Minimal tracing: nested spans written as JSON lines to logs/traces.jsonl.
 *
 * <pre>{@code
 * try (Tracing.Span s = Tracing.span("agent.run", Map.of("customer_id", "CUST-1001"))) {
 *     ...
 *     s.put("tool_calls", 3);
 * }
 * }</pre>
 * Call {@code s.error(e)} in a catch block to mark the span as failed.
 */
public final class Tracing {

    private static final ThreadLocal<String> TRACE_ID = new ThreadLocal<>();
    private static final ThreadLocal<Deque<String>> STACK = ThreadLocal.withInitial(ArrayDeque::new);

    private Tracing() {}

    public static Span span(String name) {
        return new Span(name, Map.of());
    }

    public static Span span(String name, Map<String, ?> attrs) {
        return new Span(name, attrs);
    }

    /** One span. Close it (try-with-resources) to write it. */
    public static final class Span implements AutoCloseable {
        private final String name;
        private final String traceId;
        private final String spanId;
        private final String parentId;
        private final boolean root;
        private final long start = System.nanoTime();
        private final Map<String, Object> record = new LinkedHashMap<>();
        private String status = "ok";

        Span(String name, Map<String, ?> attrs) {
            this.name = name;
            this.root = TRACE_ID.get() == null;
            if (root) {
                TRACE_ID.set(UUID.randomUUID().toString().replace("-", "").substring(0, 16));
            }
            this.traceId = TRACE_ID.get();
            this.spanId = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
            this.parentId = STACK.get().peek();
            STACK.get().push(spanId);
            record.putAll(attrs);
        }

        public Span put(String key, Object value) {
            record.put(key, value);
            return this;
        }

        public Span error(Throwable e) {
            status = "error";
            record.put("error", e.toString());
            return this;
        }

        public String traceId() {
            return traceId;
        }

        @Override
        public void close() {
            STACK.get().remove(spanId);
            if (root) {
                TRACE_ID.remove();
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("ts", Instant.now().toString());
            row.put("trace_id", traceId);
            row.put("span_id", spanId);
            row.put("parent_id", parentId);
            row.put("name", name);
            row.put("status", status);
            row.put("duration_ms", Math.round((System.nanoTime() - start) / 100_000.0) / 10.0);
            row.putAll(record);
            Json.appendLine(Config.logDir().resolve("traces.jsonl"), row);
        }
    }
}
