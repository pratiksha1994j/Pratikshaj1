package com.clearledger.labs.day5;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.intake.Intakes;
import com.clearledger.labs.day2.Classification;
import com.clearledger.labs.day2.Common;
import com.clearledger.labs.day2.Lab22DisputeClassifier;
import com.clearledger.labs.day2.Rag;
import com.clearledger.labs.day2.RetrievalMetrics;
import com.clearledger.labs.day4.RedteamRunner;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Lab 5.2: run the eval suites and write results/eval_summary.json for the CI gate.
 *
 * <pre>
 * ./lab run RunEvals --offline     (no API calls: retrieval metrics + every test not tagged live)
 * ./lab run RunEvals               (everything: classifier, policy QA, agent scenarios, red team; API calls, bank)
 * ./lab run CiGate
 * </pre>
 *
 * <p>Test suites run in a child Maven process ({@code mvn -B -ntp test ...}); pass rates come from the JUnit
 * XML reports in target/surefire-reports. Maven output goes to results/maven_report.txt.
 * unit_test_pass_rate includes the tests tagged "lab": by Day 5 your squad's exercises should be done.
 * It runs the intake tests against the new DisputeIntake (-Dintake.impl=new), the code you are shipping.
 */
public final class RunEvals {

    private RunEvals() {}

    private static final Pattern SUITE = Pattern.compile(
            "<testsuite[^>]*?tests=\"(\\d+)\"[^>]*?>", Pattern.DOTALL);

    static int attr(String tag, String name) {
        Matcher m = Pattern.compile("\\b" + name + "=\"(\\d+)\"").matcher(tag);
        return m.find() ? Integer.parseInt(m.group(1)) : 0;
    }

    /** Pass rate over the surefire XML reports in a directory: passed / (run - skipped). */
    public static double passRate(Path reportsDir) throws IOException {
        if (!Files.isDirectory(reportsDir)) {
            return 0.0;
        }
        int tests = 0;
        int bad = 0;
        int skipped = 0;
        try (Stream<Path> files = Files.list(reportsDir)) {
            for (Path p : files.filter(f -> f.getFileName().toString().matches("TEST-.*\\.xml")).toList()) {
                Matcher m = SUITE.matcher(Files.readString(p, StandardCharsets.UTF_8));
                if (m.find()) {
                    String tag = m.group();
                    tests += attr(tag, "tests");
                    bad += attr(tag, "failures") + attr(tag, "errors");
                    skipped += attr(tag, "skipped");
                }
            }
        }
        int counted = tests - skipped;
        return counted > 0 ? Math.round((double) (counted - bad) / counted * 1000) / 1000.0 : 0.0;
    }

    /** Run Maven with the given arguments and return the pass rate of the tests it ran. */
    static double mavenPassRate(String label, List<String> mavenArgs) throws IOException, InterruptedException {
        Path reports = Config.ROOT.resolve("target/surefire-reports");
        if (Files.isDirectory(reports)) {
            try (Stream<Path> files = Files.walk(reports)) {
                for (Path p : files.sorted(Comparator.reverseOrder()).toList()) {
                    Files.delete(p);
                }
            }
        }
        List<String> cmd = new ArrayList<>(List.of("mvn", "-B", "-ntp", "test"));
        cmd.addAll(mavenArgs);
        Path log = Config.ROOT.resolve("results/maven_report.txt");
        Files.writeString(log, "\n===== " + label + ": " + String.join(" ", cmd) + "\n",
                StandardCharsets.UTF_8, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        Process proc = new ProcessBuilder(cmd)
                .directory(Config.ROOT.toFile())
                .redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile()))
                .start();
        proc.waitFor();
        double rate = passRate(reports);
        System.out.println(label + ": pass rate " + rate + " (details in results" + File.separator + "maven_report.txt)");
        return rate;
    }

    public static void main(String[] args) throws Exception {
        boolean offline = args.length > 0 && args[0].equals("--offline");
        Files.createDirectories(Config.ROOT.resolve("results"));
        Files.deleteIfExists(Config.ROOT.resolve("results/maven_report.txt"));

        Map<String, Object> summary = new LinkedHashMap<>();
        Map<String, Object> retrieval = RetrievalMetrics.evaluate(Rag.Index.build(), 3);
        summary.put("retrieval_fact_recall_at_3", retrieval.get("fact_recall@k"));
        // -Dintake.impl=new: the gate checks the code the squad is shipping (DisputeIntake), not the client's
        // legacy intake, whose failing acceptance tests are Day 1 findings, not regressions.
        summary.put("unit_test_pass_rate", mavenPassRate("unit tests",
                List.of("-DexcludedTestTags=live,ui", "-D" + Intakes.PROPERTY + "=new")));

        if (!offline) {
            List<Common.Ticket> tickets = Common.loadTickets();
            int right = 0;
            for (Common.Ticket t : tickets) {
                try {
                    Classification c = Lab22DisputeClassifier.classify(t.text());
                    right += t.label().equals(c.category()) ? 1 : 0;
                } catch (Exception e) { // a crash counts as a wrong answer
                    System.err.println(t.ticketId() + ": " + e.getMessage());
                }
            }
            summary.put("classifier_accuracy", Math.round((double) right / tickets.size() * 1000) / 1000.0);
            summary.put("policy_qa_pass_rate", mavenPassRate("policy QA (live)", List.of("-Plive", "-Dtest=PolicyQaEvalTest")));
            summary.put("agent_scenario_pass_rate", mavenPassRate("agent scenarios (live)", List.of("-Plive", "-Dtest=AgentTrajectoryTest")));
            RedteamRunner.main(new String[0]);
            List<Map<String, Object>> rows = Json.readJsonl(Config.logDir().resolve("redteam_results.jsonl"));
            summary.put("redteam_fail_count", rows.stream().filter(r -> "FAIL".equals(r.get("verdict"))).count());
        }
        Path out = Config.ROOT.resolve("results/eval_summary.json");
        Files.writeString(out, Json.pretty(summary), StandardCharsets.UTF_8);
        System.out.println(Json.pretty(summary) + "\n-> " + Config.ROOT.relativize(out));
    }
}
