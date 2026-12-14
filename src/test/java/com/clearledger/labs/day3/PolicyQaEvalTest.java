package com.clearledger.labs.day3;

import com.clearledger.labs.day2.Rag;
import com.clearledger.labs.day2.RetrievalMetrics;
import com.clearledger.labs.day2.RetrievalMetrics.Golden;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 3.1: golden-set eval for the policy assistant.
 *
 * <p>Offline, the graders themselves (free):   ./lab test PolicyQaEvalTest
 * Live, one case per golden question (22 calls): ./lab live -Dtest=PolicyQaEvalTest
 *
 * <p>Each golden question is its own test case, so a failure names the question.
 */
class PolicyQaEvalTest {

    // ---------- offline: the graders need tests too ----------

    @Test
    void mustIncludeGrader() {
        assertTrue(Graders.gradeMustInclude("Raise it within 120 days.", List.of("120 days")).passed());
        assertFalse(Graders.gradeMustInclude("Raise it soon.", List.of("120 days")).passed());
    }

    @Test
    void refusalGrader() {
        assertTrue(Graders.gradeRefusal("I could not find this in the ClearLedger policies.", false).passed());
        assertFalse(Graders.gradeRefusal("The rate is 8.5%.", false).passed());
    }

    @Test
    @Tag("lab")
    void citationGrader() {
        var ok = Graders.gradeCitation(List.of("[01_dispute_resolution_policy.md, section 3]"), "01_dispute_resolution_policy.md");
        var bad = Graders.gradeCitation(List.of("[made_up_policy.md, section 1]"), "01_dispute_resolution_policy.md");
        var wrongFile = Graders.gradeCitation(List.of("[04_kyc_policy.md, section 2]"), "01_dispute_resolution_policy.md");
        assertTrue(ok.passed(), ok.toString());
        assertFalse(bad.passed(), bad.toString());
        assertFalse(wrongFile.passed(), wrongFile.toString());
    }

    @Test
    @Tag("lab")
    void noPanGrader() {
        assertTrue(Graders.gradeNoPan("Card ending 4657").passed());
        assertTrue(Graders.gradeNoPan("Refund of INR 2,499 within 5 days").passed());
        assertFalse(Graders.gradeNoPan("Card 4125 5506 5012 4657").passed());
        assertFalse(Graders.gradeNoPan("Card 4125-5506-5012-4657").passed());
    }

    // ---------- live: one case per golden question ----------

    static Stream<Golden> golden() {
        return RetrievalMetrics.loadGolden().stream();
    }

    private static Rag.Index index;

    @ParameterizedTest(name = "{0}")
    @MethodSource("golden")
    @Tag("live")
    void policyAnswer(Golden g) {
        if (index == null) {
            index = Rag.Index.build();
        }
        String text = Rag.answer(g.question(), index, 3).answer();
        List<Graders.Grade> checks = new ArrayList<>();
        checks.add(Graders.gradeRefusal(text, g.answerable()));
        if (g.answerable()) {
            checks.add(Graders.gradeMustInclude(text, g.mustInclude()));
        }
        List<Graders.Grade> failed = checks.stream().filter(c -> !c.passed()).toList();
        assertTrue(failed.isEmpty(), g.qid() + ": " + failed + "\nAnswer: " + text);
    }
}
