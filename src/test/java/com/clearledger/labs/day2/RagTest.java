package com.clearledger.labs.day2;

import com.clearledger.labs.day2.Rag.Answer;
import com.clearledger.labs.day2.Rag.Chunk;
import com.clearledger.labs.day2.Rag.Index;
import com.clearledger.testsupport.FakeClaude;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Labs 2.4 and 2.5. Untagged tests pass on the starter and must keep passing.
 * Tests tagged "lab" fail until you finish the TODOs:  ./lab test RagTest
 * The live test calls Claude:  ./lab live -Dtest=RagTest
 */
class RagTest {

    static final String DISPUTE_POLICY = "01_dispute_resolution_policy.md";
    static final String QUESTION = "How many days does a customer have to raise a card dispute?";

    @Test
    void tokenizerKeepsNumbersAndDropsStopwords() {
        List<String> tokens = Bm25.tokenize("The customer has 120 days to raise a dispute");
        assertTrue(tokens.contains("120"), tokens.toString());
        assertFalse(tokens.contains("the"), tokens.toString());
    }

    @Test
    void indexCoversEveryPolicyFile() {
        Set<String> docs = Index.build().chunks().stream().map(Chunk::doc).collect(Collectors.toSet());
        assertEquals(Rag.loadPolicies().keySet(), docs);
    }

    @Test
    void disputeQuestionFindsTheDisputePolicy() {
        List<String> docs = Index.build().search(QUESTION, 3).stream().map(Chunk::doc).toList();
        assertTrue(docs.contains(DISPUTE_POLICY), docs.toString());
    }

    @Test
    void everyAnswerableQuestionHitsItsPolicyInTheTop3() {
        assertEquals(1.0, RetrievalMetrics.evaluate(Index.build(), 3).get("hit@k"));
    }

    @Test
    void answerSendsTheQuestionAndPolicyTextToClaude() {
        String reply = "{\"chunk_ids\":[],\"answerable\":true,\"answer\":\"120 days\",\"citations\":[]}";
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(reply).replyText(reply);
            Answer a = Rag.answer(QUESTION, Index.build(), 3);
            String sent = fake.requests().getLast().get("messages").toString();
            assertTrue(sent.contains(QUESTION));
            assertTrue(sent.contains(DISPUTE_POLICY), "the answer prompt should carry the retrieved policy text");
            assertEquals(3, a.chunks().size());
        }
    }

    // ---- Lab 2.4 (developers) ----

    @Test
    @Tag("lab")
    void chunksFollowPolicySections() {
        List<Chunk> chunks = Index.build().chunks();
        for (Chunk c : chunks) {
            assertTrue(c.chunkId().contains("#s"), "chunk id should name the section: " + c.chunkId());
            assertFalse(c.section().isBlank(), "chunk should carry its heading: " + c.chunkId());
        }
        assertEquals(33, chunks.size(), "one chunk per '## ' section across the 8 policies");
    }

    @Test
    @Tag("lab")
    void answerIsStructuredAndCited() {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText("{\"chunk_ids\":[]}")
                .replyText("{\"answerable\":true,\"answer\":\"120 days.\","
                        + "\"citations\":[\"[01_dispute_resolution_policy.md, section 3]\"]}");
            Answer a = Rag.answer(QUESTION, Index.build(), 3);
            assertEquals(Boolean.TRUE, a.answerable(), "answer() should return the answerable flag");
            assertFalse(a.citations().isEmpty(), "answer() should return citations");
            Map<String, Object> last = fake.requests().getLast();
            assertTrue(String.valueOf(last.get("output_config")).contains("json_schema"),
                    "use structured outputs for the answer");
        }
    }

    @Test
    @Tag("lab")
    void rerankLetsClaudePick() {
        List<Chunk> candidates = Index.build().search(QUESTION, 8);
        List<String> wanted = List.of(candidates.get(5).chunkId(), candidates.get(6).chunkId(), candidates.get(7).chunkId());
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText("{\"chunk_ids\":[\"" + String.join("\",\"", wanted) + "\"]}");
            List<String> picked = Rag.rerank(QUESTION, candidates, 3).stream().map(Chunk::chunkId).toList();
            assertEquals(wanted, picked);
        }
    }

    // ---- Lab 2.5 (testers) ----

    @Test
    @Tag("lab")
    void mrrIsReported() {
        double mrr = RetrievalMetrics.mrr(Index.build());
        assertTrue(mrr > 0 && mrr <= 1, "MRR must be between 0 and 1, got " + mrr);
    }

    @Test
    @Tag("lab")
    void missesSayWhatIsMissing() {
        List<?> misses = (List<?>) RetrievalMetrics.evaluate(Index.build(), 1).get("misses");
        assertFalse(misses.isEmpty());
        Map<?, ?> first = assertInstanceOf(Map.class, misses.getFirst(), "a miss should be {qid, doc_hit, missing_facts}");
        assertTrue(first.containsKey("missing_facts"));
        assertTrue(first.containsKey("doc_hit"));
    }

    // ---- Live (calls Claude, costs a few cents) ----

    @Test
    @Tag("live")
    void liveAnswerSaysWhenThePoliciesAreSilent() {
        Answer a = Rag.answer("What is ClearLedger's home loan interest rate?");
        assertEquals(Boolean.FALSE, a.answerable(), a.answer());
    }
}
