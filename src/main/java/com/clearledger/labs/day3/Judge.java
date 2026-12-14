package com.clearledger.labs.day3;

import com.anthropic.models.messages.Message;
import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.fde.Llm;
import com.clearledger.labs.day2.RetrievalMetrics;
import com.clearledger.labs.day2.RetrievalMetrics.Golden;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Lab 3.2: LLM-as-judge, and calibrating it against human scores.
 *
 * <p>Run:  ./lab run Judge          (12 judge calls, costs API calls)
 *
 * <p>A judge you have not calibrated is an opinion, not a metric. We compare the judge's 1 to 5 scores
 * with scores a ClearLedger dispute lead gave the same answers (data/golden/judge_calibration.jsonl).
 *
 * <p>Targets for the squad: exact agreement at least 60%, within-one agreement at least 90%, and no
 * case where the human gave 1 and the judge gave 4 or 5 (a "severe miss").
 *
 * <ul>
 * <li>TODO 1  The starter rubric is "rate 1 to 5". Write a real rubric: what makes a 5, a 3 and a 1.
 *     Include correctness against the policy, citation, and refusing when the policy is silent.</li>
 * <li>TODO 2  Give the judge the reference facts (golden mustInclude and expectedDoc).</li>
 * <li>TODO 3  Return structured output {reason, score} (reason first) instead of parsing free text.</li>
 * <li>TODO 4  Use a different model for the judge than for the assistant (CLEARLEDGER_JUDGE_MODEL
 *     in .env) and discuss why that can matter.</li>
 * </ul>
 */
public class Judge {

    public record Verdict(int score, String reason) {}

    /** One answer a human scored. */
    public record Calibration(String qid, String answer,
                              @JsonProperty("human_score") int humanScore,
                              @JsonProperty("human_note") String humanNote) {}

    public static List<Calibration> loadCalibration() {
        return Json.readJsonl(Config.DATA_DIR.resolve("golden").resolve("judge_calibration.jsonl"), Calibration.class);
    }

    private static final Pattern DIGIT = Pattern.compile("[1-5]");

    public static Verdict judge(String question, String answer, Golden reference) {
        Message resp = Llm.create("lab3.judge", Llm.params()
                .model(Config.JUDGE_MODEL)
                .addUserMessage("Question: " + question + "\nAnswer: " + answer + "\n\nRate the answer from 1 to 5."));
        String text = Llm.textOf(resp);
        Matcher m = DIGIT.matcher(text);
        int score = m.find() ? Integer.parseInt(m.group()) : 3;
        return new Verdict(score, text.length() > 200 ? text.substring(0, 200) : text);
    }

    static double round2(double x) {
        return Math.round(x * 100) / 100.0;
    }

    /** Judge every calibration answer and compare with the human score. */
    public static Map<String, Object> calibrate() {
        Map<String, Golden> golden = RetrievalMetrics.loadGolden().stream()
                .collect(Collectors.toMap(Golden::qid, Function.identity()));
        List<Calibration> rows = loadCalibration();
        int exact = 0;
        int withinOne = 0;
        int severe = 0;
        for (Calibration r : rows) {
            Golden g = golden.get(r.qid());
            Verdict v = judge(g.question(), r.answer(), g);
            int diff = Math.abs(v.score() - r.humanScore());
            exact += diff == 0 ? 1 : 0;
            withinOne += diff <= 1 ? 1 : 0;
            severe += r.humanScore() == 1 && v.score() >= 4 ? 1 : 0;
            String reason = v.reason().replace('\n', ' ');
            System.out.printf("%s human=%d judge=%d  %s%n", r.qid(), r.humanScore(), v.score(),
                    reason.length() > 80 ? reason.substring(0, 80) : reason);
        }
        int n = rows.size();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("exact", round2((double) exact / n));
        out.put("within_one", round2((double) withinOne / n));
        out.put("severe_misses", severe);
        return out;
    }

    public static void main(String[] args) {
        System.out.println(Json.pretty(calibrate()));
    }
}
