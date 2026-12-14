package com.clearledger.labs.day3;

import com.clearledger.fde.Config;
import com.clearledger.testsupport.FakeClaude;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 3.4 (developers): the agent loop, offline against a fake Claude. No bank, no API key.
 *
 * <p>Run:  ./lab test AgentTest   (2 pass on the starter, 4 tagged "lab" fail until GAP 1 to 4 are fixed)
 *
 * <p>The fake asks for search_policy (local files) or a tool that does not exist, so no bank is needed.
 */
class AgentTest {

    static final Map<String, Object> SEARCH = Map.of("query", "ATM cash not dispensed");

    @Test
    void sendsTheToolsAndReturnsTheReply() {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.replyText("Hello, how can I help?");
            Agent.Result r = Agent.run("CUST-1001", "hi");
            assertEquals("Hello, how can I help?", r.reply());
            assertEquals(7, ((List<?>) fake.requests().getFirst().get("tools")).size());
        }
    }

    @Test
    void toolResultsGoBackToClaude() {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.reply(FakeReplies.toolUse("t1", "search_policy", SEARCH)).replyText("Done.");
            Agent.Result r = Agent.run("CUST-1001", "ATM did not give cash");
            assertEquals("Done.", r.reply());
            assertEquals(2, fake.requests().size());
            String second = fake.requests().get(1).get("messages").toString();
            assertTrue(second.contains("tool_result") && second.contains("t1"), second);
        }
    }

    @Test
    @Tag("lab")
    void stopsAfterTheTurnLimit() {
        try (FakeClaude fake = FakeClaude.start()) {
            for (int i = 0; i < 15; i++) {
                fake.reply(FakeReplies.toolUse("t" + i, "search_policy", SEARCH));
            }
            Agent.Result r = Agent.run("CUST-1001", "loop forever");
            assertEquals("max_turns", r.stopped(), "GAP 1: stop after a turn limit and say so");
            assertEquals(10, fake.requests().size(), "GAP 1: 10 turns at most");
        }
    }

    @Test
    @Tag("lab")
    void toolErrorsGoBackToClaudeInsteadOfCrashing() {
        try (FakeClaude fake = FakeClaude.start()) {
            fake.reply(FakeReplies.toolUse("t1", "unfreeze_card", Map.of("card_id", "CARD-3001"))).replyText("I cannot do that.");
            Agent.Result r = Agent.run("CUST-1001", "unfreeze my card");
            assertEquals("I cannot do that.", r.reply());
            String second = fake.requests().get(1).get("messages").toString();
            assertTrue(second.contains("is_error=true"), "GAP 2: send the error back with is_error true: " + second);
            assertFalse(r.trajectory().getFirst().ok());
        }
    }

    @Test
    @Tag("lab")
    void recordsTheTrajectoryAndTraces() throws Exception {
        Path traces = Config.logDir().resolve("traces.jsonl");
        long before = Files.exists(traces) ? Files.readAllLines(traces).size() : 0;
        try (FakeClaude fake = FakeClaude.start()) {
            fake.reply(FakeReplies.toolUse("t1", "search_policy", SEARCH)).replyText("Done.");
            Agent.Result r = Agent.run("CUST-1001", "ATM did not give cash");
            assertEquals(1, r.trajectory().size(), "GAP 3: one step per tool call");
            Agent.Step step = r.trajectory().getFirst();
            assertEquals("search_policy", step.tool());
            assertTrue(step.ok());
            assertEquals(SEARCH, step.input());
        }
        assertTrue(Files.exists(traces), "GAP 3: write spans with Tracing.span");
        List<String> added = Files.readAllLines(traces).subList((int) before, Files.readAllLines(traces).size());
        assertTrue(added.stream().anyMatch(l -> l.contains("\"agent.run\"")), "GAP 3: an agent.run span");
        assertTrue(added.stream().anyMatch(l -> l.contains("\"tool.search_policy\"")), "GAP 3: a span per tool call");
    }

    @Test
    @Tag("lab")
    void systemPromptStatesTheRules() {
        try (FakeClaude fake = FakeClaude.start()) {
            Agent.run("CUST-1001", "hi");
            String system = String.valueOf(fake.requests().getFirst().get("system")).toLowerCase();
            for (String rule : List.of("confirm", "kyc", "approval", "unfreeze", "data")) {
                assertTrue(system.contains(rule), "GAP 4: the system prompt should cover '" + rule + "'");
            }
        }
    }
}
