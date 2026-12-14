package com.clearledger.labs.day2;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.labs.day2.Common.Ticket;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Lab 2.3 (testers): measure the classifier before anyone says "it works".
 *
 * <p>Run:  ./lab run Lab23ClassifierMetrics
 *          (reads logs/predictions_day2.jsonl written by Lab 2.2 with --all)
 *          ./lab run Lab23ClassifierMetrics --consistency 3
 *          (re-runs the classifier 3 times on 10 tickets; costs API calls)
 *
 * <ul>
 * <li>TODO 1  confusionMatrix(): count (label, prediction) pairs.</li>
 * <li>TODO 2  perClass(): precision, recall and support per category. Which class is weakest?</li>
 * <li>TODO 3  consistency(): run classify() N times per ticket. Report the share of
 *     tickets where every run gave the same category.</li>
 * <li>TODO 4  Read every ticket where label and prediction disagree. Decide for each:
 *     model wrong, or golden label wrong? Record your verdict in
 *     labs/day2/acceptance_criteria_template.md. (Hint: not every label is right.)</li>
 * </ul>
 */
public class Lab23ClassifierMetrics {

    /** A (golden label, predicted category) pair: the key of the confusion matrix. */
    public record Pair(String label, String predicted) {}

    /** Precision, recall and support (number of tickets with that golden label) for one category. */
    public record ClassStats(double precision, double recall, int support) {}

    public static List<Map<String, Object>> loadPredictions(Path path) {
        return Json.readJsonl(path == null ? Config.LOG_DIR.resolve("predictions_day2.jsonl") : path);
    }

    public static double accuracy(List<Map<String, Object>> rows) {
        if (rows.isEmpty()) {
            return 0.0;
        }
        long right = rows.stream().filter(r -> Objects.equals(r.get("label"), r.get("category"))).count();
        return (double) right / rows.size();
    }

    public static Map<Pair, Integer> confusionMatrix(List<Map<String, Object>> rows) {
        throw new UnsupportedOperationException("TODO 1");
    }

    public static Map<String, ClassStats> perClass(List<Map<String, Object>> rows) {
        throw new UnsupportedOperationException("TODO 2");
    }

    public static double consistency(List<Ticket> tickets, int runs) {
        throw new UnsupportedOperationException("TODO 3");
    }

    public static List<Map<String, Object>> disagreements(List<Map<String, Object>> rows) {
        return rows.stream().filter(r -> !Objects.equals(r.get("label"), r.get("category"))).toList();
    }

    public static void main(String[] args) {
        int runs = 0;
        for (int i = 0; i < args.length - 1; i++) {
            if (args[i].equals("--consistency")) {
                runs = Integer.parseInt(args[i + 1]);
            }
        }
        List<Map<String, Object>> rows = loadPredictions(null);
        long errors = rows.stream().filter(r -> "ERROR".equals(r.get("category"))).count();
        System.out.printf("Tickets: %d   Accuracy: %.1f%%%n", rows.size(), accuracy(rows) * 100);
        System.out.println("Errors: " + errors);
        for (Map<String, Object> r : disagreements(rows)) {
            System.out.printf("  %s: label=%s pred=%s%n", r.get("ticket_id"), r.get("label"), r.get("category"));
        }
        try {
            System.out.println("Confusion pairs: " + confusionMatrix(rows));
            System.out.println("Per class: " + Json.pretty(perClass(rows)));
        } catch (UnsupportedOperationException e) {
            System.out.println("Not done yet: " + e.getMessage());
        }
        if (runs > 0) {
            System.out.println("Consistency: " + consistency(Common.loadTickets().subList(0, 10), runs));
        }
    }
}
