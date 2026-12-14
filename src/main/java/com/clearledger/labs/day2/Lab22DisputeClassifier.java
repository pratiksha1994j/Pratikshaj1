package com.clearledger.labs.day2;

import com.anthropic.models.messages.Message;
import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.fde.Llm;
import com.clearledger.labs.day2.Common.Ticket;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Lab 2.2 (developers): dispute ticket classifier.
 *
 * <p>Goal: turn a free-text customer complaint into a validated {@link Classification}.
 *
 * <p>Run:  ./lab run Lab22DisputeClassifier          (first 5 tickets)
 *          ./lab run Lab22DisputeClassifier --all    (all 40, writes logs/predictions_day2.jsonl)
 *
 * <p>The starter works on a good day. Your job is to make it work every day.
 *
 * <ul>
 * <li>TODO 1  Replace "please reply in JSON" with structured outputs:
 *     {@code .outputConfig(OutputConfig.builder().format(Llm.jsonFormat(SCHEMA)).build())}
 *     Use enums for category and priority. Set additionalProperties to false.</li>
 * <li>TODO 2  Call {@code Classification.validate()} on the result. On a validation or JSON
 *     error, retry once, then return category "OTHER" with confidence 0 and needs_review true.</li>
 * <li>TODO 3  Handle a refusal: Llm.create throws Llm.RefusalException. Do not crash the batch.</li>
 * <li>TODO 4  Put the category definitions from the Dispute Resolution Policy (section 2)
 *     in the system prompt so the model uses the bank's meaning of each code.</li>
 * </ul>
 */
public class Lab22DisputeClassifier {

    static final String SYSTEM = "You classify bank dispute tickets.";

    public static Classification classify(String ticketText) throws IOException {
        String prompt = "Classify this ticket into one of " + Common.CATEGORIES
                + " and a priority P1, P2 or P3. "
                + "Please reply in JSON with keys category, priority, confidence, rationale.\n\n"
                + "Ticket: " + ticketText;
        Message resp = Llm.create("lab2.2.classify", Llm.params()
                .system(SYSTEM)
                .addUserMessage(prompt));
        // breaks when the model adds prose or code fences
        return Json.parse(Llm.textOf(resp), Classification.class);
    }

    public static void main(String[] args) throws IOException {
        boolean all = Arrays.asList(args).contains("--all");
        List<Ticket> tickets = Common.loadTickets();
        if (!all) {
            tickets = tickets.subList(0, 5);
        }
        Path out = Config.logDir().resolve("predictions_day2.jsonl");
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out, StandardCharsets.UTF_8))) {
            for (Ticket t : tickets) {
                Map<String, Object> pred;
                try {
                    pred = classify(t.text()).toMap();
                } catch (Exception e) { // starter: record the failure and move on
                    pred = new LinkedHashMap<>();
                    pred.put("category", "ERROR");
                    pred.put("priority", null);
                    pred.put("error", e.toString());
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("ticket_id", t.ticketId());
                row.put("label", t.label());
                row.putAll(pred);
                w.println(Json.write(row));
                System.out.printf("%s  label=%-11s pred=%s%n", t.ticketId(), t.label(), pred.get("category"));
            }
        }
        System.out.println("Predictions written to " + out);
    }
}
