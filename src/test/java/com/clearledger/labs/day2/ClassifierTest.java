package com.clearledger.labs.day2;

import com.clearledger.fde.Json;
import com.clearledger.testsupport.FakeClaude;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 2.2. Offline: a fake Messages API stands in for Claude, so these cost nothing.
 * Untagged tests pass on the starter and must keep passing.
 * Tests tagged "lab" fail until you finish the TODOs:  ./lab test ClassifierTest
 */
class ClassifierTest {

    static final String TICKET = "I was charged twice for the same speaker, both 2499, only one order placed";
    static final String GOOD = """
            {"category":"DUPL","priority":"P2","confidence":0.92,"rationale":"Same merchant and amount twice."}""";
    static final String BAD_CATEGORY = """
            {"category":"DOUBLE","priority":"P2","confidence":0.9,"rationale":"Charged twice."}""";

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object o) {
        return (Map<String, Object>) o;
    }

    @Test
    void validateRejectsACategoryThePolicyDoesNotHave() {
        Classification c = new Classification("DOUBLE", "P2", 0.9, "x", false);
        assertThrows(IllegalArgumentException.class, c::validate);
    }

    @Test
    void aCleanJsonReplyBecomesAClassification() throws Exception {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(GOOD);
            Classification c = Lab22DisputeClassifier.classify(TICKET);
            assertEquals("DUPL", c.category());
            assertEquals("P2", c.priority());
        }
    }

    @Test
    @Tag("lab")
    void todo1AsksForStructuredOutputsWithEnums() throws Exception {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(GOOD);
            Lab22DisputeClassifier.classify(TICKET);
            Map<String, Object> sent = fake.requests().get(0);
            assertTrue(sent.get("output_config") instanceof Map, "no output_config in the request");
            Map<String, Object> format = map(map(sent.get("output_config")).get("format"));
            assertEquals("json_schema", format.get("type"));
            Map<String, Object> schema = map(format.get("schema"));
            assertEquals(false, schema.get("additionalProperties"));
            Map<String, Object> props = map(schema.get("properties"));
            assertEquals(Common.CATEGORIES, map(props.get("category")).get("enum"));
            assertEquals(Common.PRIORITIES, map(props.get("priority")).get("enum"));
        }
    }

    @Test
    @Tag("lab")
    void todo2RetriesOnceWhenTheAnswerBreaksTheContract() throws Exception {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(BAD_CATEGORY).replyText(GOOD);
            Classification c = Lab22DisputeClassifier.classify(TICKET);
            assertEquals("DUPL", c.category());
            assertEquals(false, c.needsReview());
            assertEquals(2, fake.requests().size());
        }
    }

    @Test
    @Tag("lab")
    void todo2GivesUpAfterOneRetryAndFlagsForReview() throws Exception {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText("Sure! Here is the JSON: ```{oops```").replyText(BAD_CATEGORY).replyText(GOOD);
            Classification c = Lab22DisputeClassifier.classify(TICKET);
            assertEquals("OTHER", c.category());
            assertEquals(0.0, c.confidence());
            assertTrue(c.needsReview());
            assertEquals(2, fake.requests().size(), "one call plus one retry, no more");
        }
    }

    @Test
    @Tag("lab")
    void todo3ARefusalDoesNotCrash() throws Exception {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyRefusal();
            Classification c = Lab22DisputeClassifier.classify(TICKET);
            assertEquals("OTHER", c.category());
            assertTrue(c.needsReview());
        }
    }

    @Test
    @Tag("lab")
    void todo4SystemPromptDefinesEveryCategory() throws Exception {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText(GOOD);
            Lab22DisputeClassifier.classify(TICKET);
            String system = Json.write(fake.requests().get(0).get("system"));
            for (String code : List.of("UNAUTH", "DUPL", "ATM_FAIL", "UPI_FAIL", "NOT_RECV", "AMT_ERR", "LOST_STOLEN")) {
                assertTrue(system.contains(code), "system prompt does not define " + code);
            }
        }
    }
}
