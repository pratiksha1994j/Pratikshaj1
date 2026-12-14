package com.clearledger.labs.day2;

import com.clearledger.labs.day2.Common.Ticket;
import com.clearledger.labs.day2.Lab23ClassifierMetrics.ClassStats;
import com.clearledger.labs.day2.Lab23ClassifierMetrics.Pair;
import com.clearledger.testsupport.FakeClaude;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Lab 2.3. Offline. Untagged tests pass on the starter.
 * Tests tagged "lab" fail until you finish the TODOs:  ./lab test ClassifierMetricsTest
 */
class ClassifierMetricsTest {

    static Map<String, Object> row(String label, String predicted) {
        return Map.of("ticket_id", "T", "label", label, "category", predicted);
    }

    /** 6 tickets: 2 DUPL right, 1 DUPL called AMT_ERR, 1 AMT_ERR right, 1 UNAUTH called DUPL, 1 UNAUTH right. */
    static final List<Map<String, Object>> ROWS = List.of(
            row("DUPL", "DUPL"), row("DUPL", "DUPL"), row("DUPL", "AMT_ERR"),
            row("AMT_ERR", "AMT_ERR"), row("UNAUTH", "DUPL"), row("UNAUTH", "UNAUTH"));

    static String reply(String category) {
        return "{\"category\":\"" + category + "\",\"priority\":\"P2\",\"confidence\":0.9,\"rationale\":\"r\"}";
    }

    static final Ticket TICKET = new Ticket("TKT-1", "Charged twice for one order", "DUPL", "P2");

    @Test
    void accuracyCountsExactMatches() {
        assertEquals(4.0 / 6, Lab23ClassifierMetrics.accuracy(ROWS), 1e-9);
        assertEquals(2, Lab23ClassifierMetrics.disagreements(ROWS).size());
    }

    @Test
    @Tag("lab")
    void todo1ConfusionMatrixCountsEachPair() {
        Map<Pair, Integer> m = Lab23ClassifierMetrics.confusionMatrix(ROWS);
        assertEquals(2, m.get(new Pair("DUPL", "DUPL")));
        assertEquals(1, m.get(new Pair("DUPL", "AMT_ERR")));
        assertEquals(1, m.get(new Pair("UNAUTH", "DUPL")));
        assertEquals(6, m.values().stream().mapToInt(Integer::intValue).sum());
    }

    @Test
    @Tag("lab")
    void todo2PerClassPrecisionRecallAndSupport() {
        Map<String, ClassStats> s = Lab23ClassifierMetrics.perClass(ROWS);
        // DUPL: predicted 3 times, 2 right; 3 real DUPL tickets, 2 found
        assertEquals(2.0 / 3, s.get("DUPL").precision(), 0.001);
        assertEquals(2.0 / 3, s.get("DUPL").recall(), 0.001);
        assertEquals(3, s.get("DUPL").support());
        // AMT_ERR: predicted 2 times, 1 right; 1 real ticket, found
        assertEquals(0.5, s.get("AMT_ERR").precision(), 0.001);
        assertEquals(1.0, s.get("AMT_ERR").recall(), 0.001);
        // UNAUTH: predicted once, right; 2 real tickets, 1 found
        assertEquals(1.0, s.get("UNAUTH").precision(), 0.001);
        assertEquals(0.5, s.get("UNAUTH").recall(), 0.001);
    }

    @Test
    @Tag("lab")
    void todo3SameAnswerEveryRunIsConsistent() {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(reply("DUPL")).replyText(reply("DUPL")).replyText(reply("DUPL"));
            assertEquals(1.0, Lab23ClassifierMetrics.consistency(List.of(TICKET), 3), 0.001);
            assertEquals(3, fake.requests().size());
        }
    }

    @Test
    @Tag("lab")
    void todo3OneDifferentAnswerMakesATicketInconsistent() {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(reply("DUPL")).replyText(reply("AMT_ERR")).replyText(reply("DUPL"));
            assertEquals(0.0, Lab23ClassifierMetrics.consistency(List.of(TICKET), 3), 0.001);
        }
    }
}
