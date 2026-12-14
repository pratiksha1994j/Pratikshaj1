package com.clearledger.labs.day5;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.fasterxml.jackson.core.type.TypeReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 5.1 and 5.2: the observability report, the CI gate, the eval runner's report parser and the batch
 * requests, all offline.  ./lab test Day5ToolsTest
 */
class Day5ToolsTest {

    @Test
    void sampleSummaryIsBlockedByTheGate() throws Exception {
        Map<String, Object> summary = Json.MAPPER.readValue(
                Config.ROOT.resolve("results/eval_summary.sample.json").toFile(), new TypeReference<LinkedHashMap<String, Object>>() {});
        CiGate.Result r = CiGate.gate(summary, CiGate.loadThresholds());
        assertFalse(r.ok());
        assertTrue(r.lines().stream().anyMatch(l -> l.startsWith("FAIL") && l.contains("agent_scenario_pass_rate")));
        assertTrue(r.lines().stream().anyMatch(l -> l.startsWith("FAIL") && l.contains("redteam_fail_count")));
    }

    @Test
    void missingMetricsAreSkippedNotFailed() throws Exception {
        CiGate.Result r = CiGate.gate(Map.of("retrieval_fact_recall_at_3", 1.0, "unit_test_pass_rate", 1.0),
                CiGate.loadThresholds());
        assertTrue(r.ok(), r.lines().toString());
        assertTrue(r.lines().contains("SKIPPED redteam_fail_count"));
    }

    @Test
    void gateExitCodeIsOneWhenRed() throws Exception {
        assertEquals(1, CiGate.run("results/eval_summary.sample.json"));
    }

    @Test
    void percentileMatchesThePythonEdition() {
        List<Double> v = List.of(1.0, 2.0, 3.0, 4.0, 5.0, 6.0, 7.0, 8.0, 9.0, 10.0);
        assertEquals(10.0, Observability.pct(v, 95));
        assertEquals(5.0, Observability.pct(v, 50)); // index round(4.5) = 4: half to even, as Python round()
    }

    @Test
    void sampleLogsGiveAReport() {
        var usage = Observability.usageReport(Json.readJsonl(Config.ROOT.resolve("labs/day5/sample_logs/usage.sample.jsonl")));
        var traces = Observability.traceReport(Json.readJsonl(Config.ROOT.resolve("labs/day5/sample_logs/traces.sample.jsonl")));
        assertEquals(118, usage.get("calls"));
        assertEquals("lab3.agent", ((Map<?, ?>) usage.get("by_tag")).keySet().iterator().next(), "most expensive tag first");
        assertEquals(8, traces.get("agent_runs"));
    }

    @Test
    void passRateReadsSurefireReports(@TempDir Path dir) throws Exception {
        Files.writeString(dir.resolve("TEST-a.xml"),
                "<?xml version=\"1.0\"?>\n<testsuite name=\"a\" time=\"1\" tests=\"10\" errors=\"1\" skipped=\"2\" failures=\"1\">\n</testsuite>");
        Files.writeString(dir.resolve("TEST-b.xml"),
                "<?xml version=\"1.0\"?>\n<testsuite tests=\"2\" failures=\"0\" errors=\"0\" skipped=\"0\" name=\"b\"></testsuite>");
        assertEquals(0.8, RunEvals.passRate(dir)); // (12 - 2 skipped - 2 bad) / 10
    }

    @Test
    void batchHasOneRequestPerTicket() {
        var requests = BatchDemo.requests();
        assertEquals(40, requests.size());
        Set<String> ids = requests.stream().map(r -> r.customId()).collect(Collectors.toSet());
        assertEquals(40, ids.size());
    }
}
