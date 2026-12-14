package com.clearledger.labs.day5;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Lab 5.1: what did this week cost, and where did the time go?
 *
 * <pre>
 * ./lab run Observability            (logs/usage.jsonl and logs/traces.jsonl from your own runs)
 * ./lab run Observability --sample   (synthetic sample logs in labs/day5/sample_logs/, offline)
 * </pre>
 *
 * <p>usage.jsonl has one line per Claude call (written by Llm.create); traces.jsonl has one line per span
 * (written by Tracing.span).
 *
 * <p>Questions for your squad:
 * <ol>
 * <li>Which lab tag cost the most? Why?</li>
 * <li>What is the p95 latency of one agent turn? Of one whole agent run?</li>
 * <li>What share of input tokens came from cache reads? Where could caching help?</li>
 * <li>What would 10,000 disputes a month cost at today's numbers? Write it in your readout.</li>
 * </ol>
 */
public final class Observability {

    private Observability() {}

    static List<Map<String, Object>> read(Path path) {
        return Files.exists(path) ? Json.readJsonl(path) : List.of();
    }

    /** Nearest-rank percentile, same rounding as the Python edition (half to even). */
    public static double pct(List<Double> values, double p) {
        if (values.isEmpty()) {
            return 0.0;
        }
        List<Double> sorted = values.stream().sorted().toList();
        int i = (int) Math.rint(p / 100 * (sorted.size() - 1));
        return sorted.get(Math.min(sorted.size() - 1, i));
    }

    static double median(List<Double> values) {
        List<Double> s = values.stream().sorted().toList();
        int n = s.size();
        return n % 2 == 1 ? s.get(n / 2) : (s.get(n / 2 - 1) + s.get(n / 2)) / 2;
    }

    static double round(double x, int places) {
        double f = Math.pow(10, places);
        return Math.round(x * f) / f;
    }

    static double num(Map<String, Object> row, String key) {
        Object v = row.get(key);
        return v instanceof Number n ? n.doubleValue() : 0.0;
    }

    public static Map<String, Object> usageReport(List<Map<String, Object>> rows) {
        Map<String, List<Map<String, Object>>> byTag = new TreeMap<>();
        for (Map<String, Object> r : rows) {
            byTag.computeIfAbsent(String.valueOf(r.get("tag")), k -> new ArrayList<>()).add(r);
        }
        double fresh = rows.stream().mapToDouble(r -> num(r, "input_tokens")).sum();
        double cached = rows.stream().mapToDouble(r -> num(r, "cache_read_input_tokens")).sum();
        Map<String, Object> tags = new LinkedHashMap<>();
        byTag.entrySet().stream()
                .sorted(Comparator.comparingDouble(e -> -e.getValue().stream().mapToDouble(r -> num(r, "est_cost_usd")).sum()))
                .forEach(e -> {
                    List<Double> latency = e.getValue().stream().map(r -> num(r, "latency_s")).toList();
                    Map<String, Object> t = new LinkedHashMap<>();
                    t.put("calls", e.getValue().size());
                    t.put("cost_usd", round(e.getValue().stream().mapToDouble(r -> num(r, "est_cost_usd")).sum(), 4));
                    t.put("p50_s", round(median(latency), 2));
                    t.put("p95_s", round(pct(latency, 95), 2));
                    tags.put(e.getKey(), t);
                });
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("calls", rows.size());
        out.put("total_cost_usd", round(rows.stream().mapToDouble(r -> num(r, "est_cost_usd")).sum(), 4));
        out.put("cache_read_share", fresh + cached > 0 ? round(cached / (fresh + cached), 3) : 0.0);
        out.put("refusals", rows.stream().filter(r -> "refusal".equals(r.get("stop_reason"))).count());
        out.put("by_tag", tags);
        return out;
    }

    public static Map<String, Object> traceReport(List<Map<String, Object>> spans) {
        List<Map<String, Object>> runs = spans.stream().filter(s -> "agent.run".equals(s.get("name"))).toList();
        List<Map<String, Object>> turns = spans.stream().filter(s -> "agent.turn".equals(s.get("name"))).toList();
        Map<String, Long> toolErrors = new TreeMap<>();
        for (Map<String, Object> s : spans) {
            String name = String.valueOf(s.get("name"));
            if (name.startsWith("tool.")) {
                boolean failed = "error".equals(s.get("status")) || Boolean.FALSE.equals(s.get("ok"));
                toolErrors.merge(name, failed ? 1L : 0L, Long::sum);
            }
        }
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("agent_runs", runs.size());
        out.put("run_p95_ms", pct(runs.stream().map(s -> num(s, "duration_ms")).toList(), 95));
        out.put("turn_p95_ms", pct(turns.stream().map(s -> num(s, "duration_ms")).toList(), 95));
        out.put("avg_turns", runs.isEmpty() ? 0 : round(runs.stream().mapToDouble(s -> num(s, "turns")).average().orElse(0), 2));
        out.put("tool_errors", toolErrors);
        return out;
    }

    public static void main(String[] args) {
        boolean sample = args.length > 0 && args[0].equals("--sample");
        Path usage = sample ? Config.ROOT.resolve("labs/day5/sample_logs/usage.sample.jsonl") : Config.LOG_DIR.resolve("usage.jsonl");
        Path traces = sample ? Config.ROOT.resolve("labs/day5/sample_logs/traces.sample.jsonl") : Config.LOG_DIR.resolve("traces.jsonl");
        System.out.println("Reading " + Config.ROOT.relativize(usage) + " and " + Config.ROOT.relativize(traces));
        Map<String, Object> report = new LinkedHashMap<>();
        report.put("usage", usageReport(read(usage)));
        report.put("traces", traceReport(read(traces)));
        System.out.println(Json.pretty(report));
    }
}
