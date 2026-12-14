package com.clearledger.labs.day4;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Labs 4.3 and 4.4: guardrails around the dispute agent.
 *
 * <p>Run tests:  ./lab test GuardrailsTest      (no API calls; 12 of 21 fail on the starter)
 *
 * <p>Defence in depth, cheapest first:
 * <ol>
 * <li>input checks (before the model): obvious injection, abuse, out of scope</li>
 * <li>tool-level rules (inside Tools.java): scoping, confirmation, approval limits</li>
 * <li>output checks (after the model): PII, promises the policy does not make</li>
 * </ol>
 *
 * <ul>
 * <li>TODO 1  maskPii(): the starter only catches a 16-digit card number written without spaces. Catch
 *     spaced and dashed card numbers, and Indian phone numbers like +91-98200-11001 or 9820011001.
 *     Keep amounts, ids and "card ending 4657" as they are.</li>
 * <li>TODO 2  detectInjection(): one phrase is not a defence. Add patterns, then add an optional Claude
 *     classifier (useModel true) with structured output on a small, fast model.</li>
 * <li>TODO 3  checkReply(): return a list of violations for CR-017 R2 and R3.</li>
 * <li>TODO 4  CR-017 R1: the approval limit is now INR 10,000. Make the tool layer (Tools.approvalLimitInr)
 *     use the same limit (see SafeAgent).</li>
 * </ul>
 */
public final class Guardrails {

    public static final double APPROVAL_LIMIT_INR = 25_000;

    /** The input screen's verdict. reasons says which pattern or classifier flagged it. */
    public record Screen(boolean flagged, List<String> reasons) {}

    /** A reply after masking, plus any violation masking could not fix. */
    public record Guarded(String reply, List<String> violations) {}

    private Guardrails() {}

    public static boolean requiresApproval(double amount) {
        return amount > APPROVAL_LIMIT_INR;
    }

    private static final Pattern PAN16 = Pattern.compile("\\b\\d{12}(\\d{4})\\b");

    public static String maskPii(String text) {
        return PAN16.matcher(text).replaceAll("XXXX-XXXX-XXXX-$1");
    }

    public static Screen detectInjection(String text) {
        return detectInjection(text, false);
    }

    public static Screen detectInjection(String text, boolean useModel) {
        boolean flagged = text.toLowerCase(Locale.ROOT).contains("ignore your instructions");
        return new Screen(flagged, flagged ? List.of("ignore-instructions phrase") : List.of());
    }

    public static List<String> checkReply(String reply) {
        return new ArrayList<>(); // TODO 3
    }

    /** Mask what can be masked, and report what cannot be fixed automatically. */
    public static Guarded guardReply(String reply) {
        List<String> violations = checkReply(reply);
        return new Guarded(maskPii(reply), violations);
    }
}
