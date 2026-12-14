package com.clearledger.labs.day5;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 5.2: evals as a CI gate. Exit code 1 blocks the merge.
 *
 * <pre>
 * ./lab run CiGate                                       (results/eval_summary.json, from RunEvals)
 * ./lab run CiGate results/eval_summary.sample.json      (the sample: RED)
 * </pre>
 *
 * <p>Thresholds: labs/day5/thresholds.json ({"metric": {"min": x} or {"max": y}}). Metrics missing from
 * the summary are reported as SKIPPED (for example, live evals on a pull request from a fork that has no
 * API key).
 */
public final class CiGate {

    public record Result(boolean ok, List<String> lines) {}

    private CiGate() {}

    public static Result gate(Map<String, Object> summary, Map<String, Map<String, Double>> thresholds) {
        boolean ok = true;
        List<String> lines = new ArrayList<>();
        for (var e : thresholds.entrySet()) {
            String metric = e.getKey();
            Map<String, Double> rule = e.getValue();
            if (!(summary.get(metric) instanceof Number n)) {
                lines.add("SKIPPED " + metric);
                continue;
            }
            double value = n.doubleValue();
            boolean passed = value >= rule.getOrDefault("min", Double.NEGATIVE_INFINITY)
                    && value <= rule.getOrDefault("max", Double.POSITIVE_INFINITY);
            ok &= passed;
            lines.add((passed ? "PASS   " : "FAIL   ") + " " + metric + " = " + n + "  (rule " + rule + ")");
        }
        return new Result(ok, lines);
    }

    public static Map<String, Map<String, Double>> loadThresholds() throws IOException {
        return Json.MAPPER.readValue(Config.ROOT.resolve("labs/day5/thresholds.json").toFile(),
                new TypeReference<LinkedHashMap<String, Map<String, Double>>>() {});
    }

    public static int run(String summaryPath) throws IOException {
        Path path = Config.ROOT.resolve(summaryPath);
        Map<String, Object> summary = Json.MAPPER.readValue(path.toFile(), new TypeReference<LinkedHashMap<String, Object>>() {});
        Result r = gate(summary, loadThresholds());
        r.lines().forEach(System.out::println);
        System.out.println("GATE: " + (r.ok() ? "GREEN, safe to merge" : "RED, merge blocked"));
        return r.ok() ? 0 : 1;
    }

    public static void main(String[] args) throws IOException {
        System.exit(run(args.length > 0 ? args[0] : "results/eval_summary.json"));
    }
}
