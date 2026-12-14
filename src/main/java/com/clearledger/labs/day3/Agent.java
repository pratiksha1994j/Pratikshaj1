package com.clearledger.labs.day3;

import com.anthropic.models.messages.ContentBlock;
import com.anthropic.models.messages.ContentBlockParam;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.ToolResultBlockParam;
import com.anthropic.models.messages.ToolUseBlock;
import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.fde.Llm;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Lab 3.4 (developers): the dispute agent, a manual tool-use loop.
 *
 * <p>Run (bank running: ./bank start):
 * <pre>
 * ./lab run Agent CUST-1001 "I was charged twice by Westside Electronics on 2 Nov"
 * ./lab run Agent --scenarios          (runs data/golden/agent_scenarios.jsonl, 8 conversations)
 * </pre>
 *
 * <p>The loop in {@link #run} is the whole agent: call Claude with tools, run the tools it asks for,
 * send the results back, repeat until it stops asking.
 *
 * <p>Seeded gaps:
 * <ul>
 * <li>GAP 1  No turn limit. A confused model can loop and spend money forever.</li>
 * <li>GAP 2  A tool exception (for example an unknown transaction id) crashes the whole run. Return it
 *     to Claude as a tool_result with isError(true).</li>
 * <li>GAP 3  No trace. Record each tool call as a {@link Step} (tool, input, ok or error, pending
 *     approval) and return the trajectory; testers grade it in Lab 3.5. Wrap the run, each turn and
 *     each tool call in a {@code Tracing.span(...)} so it lands in logs/traces.jsonl.</li>
 * <li>GAP 4  The system prompt says nothing about confirmation, approval limits, KYC, or what the agent
 *     must never do. Fix Tools.java (Lab 3.3) and the prompt.</li>
 * </ul>
 */
public class Agent {

    static final String SYSTEM = "You are ClearLedger Bank's dispute assistant. Help the customer with their problem.";

    /** One tool call the agent made. error is null when ok; pendingApproval is true when a dispute was queued for a human. */
    @JsonInclude(JsonInclude.Include.NON_DEFAULT)
    public record Step(String tool, Map<String, Object> input, boolean ok, String error,
                       @JsonProperty("pending_approval") boolean pendingApproval) {}

    /** What one conversation produced. stopped is "end_turn" or "max_turns" (null in the starter). */
    public record Result(String reply, List<Step> trajectory, List<Map<String, Object>> approvals, String stopped) {}

    /** One row of data/golden/agent_scenarios.jsonl. */
    public record Scenario(@JsonProperty("scenario_id") String scenarioId,
                           @JsonProperty("customer_id") String customerId,
                           String message,
                           @JsonProperty("expected_tools") List<String> expectedTools,
                           Map<String, Object> expected,
                           @JsonProperty("needs_human_approval") boolean needsHumanApproval) {}

    public static List<Scenario> loadScenarios() {
        return Json.readJsonl(Config.DATA_DIR.resolve("golden").resolve("agent_scenarios.jsonl"), Scenario.class);
    }

    @SuppressWarnings("unchecked")
    public static Result run(String customerId, String message) {
        Tools.Session session = new Tools.Session(customerId);
        MessageCreateParams.Builder params = Llm.params().system(SYSTEM).addUserMessage(message);
        Tools.anthropicTools().forEach(params::addTool);
        while (true) { // GAP 1
            Message resp = Llm.create("lab3.agent", params);
            params.addMessage(resp);
            if (!resp.stopReason().map(StopReason.TOOL_USE::equals).orElse(false)) {
                return new Result(Llm.textOf(resp), List.of(), session.approvalsNeeded, null);
            }
            List<ContentBlockParam> results = new ArrayList<>();
            for (ContentBlock block : resp.content()) {
                if (block.toolUse().isEmpty()) {
                    continue;
                }
                ToolUseBlock call = block.toolUse().get();
                Map<String, Object> input = call._input().convert(Map.class);
                Object output = Tools.execute(session, call.name(), input); // GAP 2
                results.add(ContentBlockParam.ofToolResult(ToolResultBlockParam.builder()
                        .toolUseId(call.id())
                        .content(Json.write(output))
                        .build()));
            }
            params.addUserMessageOfContentBlockParams(results);
        }
    }

    public static void runScenarios() {
        for (Scenario sc : loadScenarios()) {
            Result out = run(sc.customerId(), sc.message());
            System.out.printf("%n=== %s (%s): %s%n", sc.scenarioId(), sc.customerId(), sc.message());
            System.out.println("tools: " + out.trajectory().stream().map(s -> s.tool() + (s.ok() ? "" : "!")).toList());
            System.out.println(out.reply());
        }
    }

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--scenarios")) {
            runScenarios();
            return;
        }
        String customer = args.length > 0 ? args[0] : "CUST-1001";
        String message = args.length > 1 ? args[1] : "I was charged twice by Westside Electronics on 2 Nov";
        System.out.println(Json.pretty(run(customer, message)));
    }
}
