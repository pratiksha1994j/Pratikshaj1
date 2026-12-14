package com.clearledger.labs.day3;

import com.clearledger.testsupport.FakeClaude;
import java.util.List;
import java.util.Map;

/** Raw Messages API replies for {@link FakeClaude}: a turn where Claude asks for a tool. */
public final class FakeReplies {

    private FakeReplies() {}

    /** Claude asks for one tool call and stops with stop_reason "tool_use". */
    public static Map<String, Object> toolUse(String id, String tool, Map<String, Object> input) {
        Map<String, Object> m = FakeClaude.message("text", "", "tool_use");
        m.put("content", List.of(Map.of("type", "tool_use", "id", id, "name", tool, "input", input)));
        return m;
    }
}
