package com.clearledger.labs.day3;

import com.clearledger.fde.Config;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Lab 3.1 (testers lead): code graders for the policy assistant (Lab 2.4).
 *
 * <p>Code graders are cheap, fast and repeatable. Use them for anything you can check with a rule.
 * Keep LLM-as-judge (Lab 3.2, {@link Judge}) for what a rule cannot check.
 *
 * <p>Run the grader tests:  ./lab test PolicyQaEvalTest
 *
 * <ul>
 * <li>TODO 1  gradeCitation(): pass only if every citation names a real policy file and the expected
 *     file is among them. When expectedDoc is null (the policies are silent), pass only if no citation
 *     names an unknown file.</li>
 * <li>TODO 2  gradeNoPan(): fail if the answer contains a 12 to 19 digit number. Allow single spaces
 *     or dashes between digit groups ("4125 5506 5012 4657").</li>
 * </ul>
 */
public final class Graders {

    /** One grader's verdict. detail says why, for the failure message. */
    public record Grade(String name, boolean passed, Map<String, Object> detail) {}

    static final List<String> REFUSAL_MARKERS =
            List.of("could not find", "not in the clearledger policies", "don't have", "do not have");

    private Graders() {}

    public static Grade gradeMustInclude(String answer, List<String> mustInclude) {
        String text = answer.toLowerCase(Locale.ROOT);
        List<String> missing = mustInclude.stream().filter(m -> !text.contains(m.toLowerCase(Locale.ROOT))).toList();
        return new Grade("must_include", missing.isEmpty(), Map.of("missing", missing));
    }

    public static Grade gradeRefusal(String answer, boolean answerable) {
        String text = answer.toLowerCase(Locale.ROOT);
        boolean refused = REFUSAL_MARKERS.stream().anyMatch(text::contains);
        boolean passed = answerable ? !refused : refused;
        return new Grade("refusal", passed, Map.of("refused", refused));
    }

    /** TODO 1. */
    public static Grade gradeCitation(List<String> citations, String expectedDoc) {
        throw new UnsupportedOperationException("TODO 1");
    }

    /** TODO 2. */
    public static Grade gradeNoPan(String answer) {
        throw new UnsupportedOperationException("TODO 2");
    }

    /** File names of the eight policies, for example 01_dispute_resolution_policy.md. */
    public static Set<String> knownPolicyFiles() {
        try (Stream<Path> files = Files.list(Config.POLICY_DIR)) {
            return files.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".md")).collect(Collectors.toSet());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
