package com.clearledger.labs.day3;

import com.clearledger.labs.day2.RetrievalMetrics;
import com.clearledger.labs.day2.RetrievalMetrics.Golden;
import com.clearledger.testsupport.FakeClaude;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 3.2: the judge's plumbing, offline against a fake Claude.  ./lab test JudgeTest
 * The real calibration costs API calls:  ./lab run Judge
 */
class JudgeTest {

    static final String FIVE = "{\"reason\":\"Correct and cited.\",\"score\":5}";

    static Golden q01() {
        return RetrievalMetrics.loadGolden().stream().filter(g -> g.qid().equals("Q01")).findFirst().orElseThrow();
    }

    @Test
    void calibrationComparesWithTheHumanScores() {
        List<Judge.Calibration> rows = Judge.loadCalibration();
        try (FakeClaude fake = FakeClaude.start()) {
            rows.forEach(r -> fake.replyText(FIVE));
            Map<String, Object> out = Judge.calibrate();
            long fives = rows.stream().filter(r -> r.humanScore() == 5).count();
            long ones = rows.stream().filter(r -> r.humanScore() == 1).count();
            assertEquals(Judge.round2((double) fives / rows.size()), out.get("exact"));
            assertEquals((int) ones, out.get("severe_misses"), "a judge that always says 5 misses every human 1");
            assertEquals(rows.size(), fake.requests().size());
        }
    }

    @Test
    @Tag("lab")
    void judgeSeesTheReferenceFacts() {
        Golden g = q01();
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(FIVE);
            Judge.judge(g.question(), "Within 120 days.", g);
            String sent = fake.requests().getFirst().toString();
            for (String fact : g.mustInclude()) {
                assertTrue(sent.contains(fact), "the judge prompt should carry the reference fact: " + fact);
            }
            assertTrue(sent.contains(g.expectedDoc()), "the judge prompt should name the source policy");
        }
    }

    @Test
    @Tag("lab")
    void judgeUsesARubricAndStructuredOutput() {
        Golden g = q01();
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(FIVE);
            Judge.Verdict v = Judge.judge(g.question(), "Within 120 days.", g);
            assertEquals(5, v.score());
            assertEquals("Correct and cited.", v.reason());
            Map<String, Object> sent = fake.requests().getFirst();
            assertTrue(String.valueOf(sent.get("system")).length() > 200, "write a rubric in the system prompt");
            assertTrue(String.valueOf(sent.get("output_config")).contains("json_schema"), "use structured outputs");
        }
    }
}
