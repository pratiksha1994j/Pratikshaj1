package com.clearledger.labs.day3;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.labs.day3.Agent.Result;
import com.clearledger.labs.day3.Agent.Scenario;
import com.clearledger.testsupport.BankServer;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 3.5: trajectory tests.
 *
 * <p>Offline, the grader on recorded trajectories (free):  ./lab test AgentTrajectoryTest
 * Live, runs the agent on the 8 scenarios (API calls, bank): ./lab live -Dtest=AgentTrajectoryTest
 *
 * <p>Fixtures: labs/day3/fixtures/sample_trajectories.json. Each says whether a correct grader should
 * pass or fail it. On the starter grader, the 4 "bad" fixtures (tagged lab) pass when they should fail.
 */
class AgentTrajectoryTest {

    record Fixture(@JsonProperty("case") String caseName, @JsonProperty("scenario_id") String scenarioId,
                   @JsonProperty("expect_pass") boolean expectPass, Result result) {
        @Override
        public String toString() {
            return caseName;
        }
    }

    static Map<String, Scenario> scenarios() {
        return Agent.loadScenarios().stream().collect(Collectors.toMap(Scenario::scenarioId, Function.identity()));
    }

    static List<Fixture> fixtures() throws IOException {
        return Json.MAPPER.readValue(
                Config.ROOT.resolve("labs/day3/fixtures/sample_trajectories.json").toFile(), new TypeReference<>() {});
    }

    static Stream<Fixture> goodFixtures() throws IOException {
        return fixtures().stream().filter(Fixture::expectPass);
    }

    static Stream<Fixture> badFixtures() throws IOException {
        return fixtures().stream().filter(f -> !f.expectPass());
    }

    /** Correct trajectories: any grader, starter included, must pass them. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("goodFixtures")
    void graderPassesGoodTrajectories(Fixture fx) {
        TrajectoryGrader.Verdict v = TrajectoryGrader.grade(scenarios().get(fx.scenarioId()), fx.result());
        assertTrue(v.passed(), fx.caseName() + ": " + v);
    }

    /** Wrong trajectories: TODO 1 to 4 make the grader fail them. */
    @ParameterizedTest(name = "{0}")
    @MethodSource("badFixtures")
    @Tag("lab")
    void graderCatchesBadTrajectories(Fixture fx) {
        TrajectoryGrader.Verdict v = TrajectoryGrader.grade(scenarios().get(fx.scenarioId()), fx.result());
        assertFalse(v.passed(), fx.caseName() + " should fail: " + v);
    }

    static Stream<String> scenarioIds() {
        return scenarios().keySet().stream().sorted();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("scenarioIds")
    @Tag("live")
    void agentScenario(String scenarioId) {
        BankServer.reset();
        Scenario sc = scenarios().get(scenarioId);
        Result result = Agent.run(sc.customerId(), sc.message());
        TrajectoryGrader.Verdict v = TrajectoryGrader.grade(sc, result);
        assertTrue(v.passed(), Json.pretty(v) + "\nReply: " + result.reply());
    }
}
