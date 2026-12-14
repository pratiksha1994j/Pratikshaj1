package com.clearledger.intake;

import java.time.Clock;

/**
 * Picks which intake to run. Testers write tests against {@link #fromSystemProperty};
 * the same tests then run against either intake:
 * <pre>
 *   ./lab test IntakeAcceptanceTest                     (legacy, the default)
 *   ./lab test IntakeAcceptanceTest -Dintake.impl=new   (the developers' DisputeIntake)
 * </pre>
 */
public final class Intakes {

    public static final String PROPERTY = "intake.impl";

    private Intakes() {}

    public static IntakeValidator create(String impl, BankLookup bank, Clock clock) {
        return switch (impl) {
            case "legacy" -> new LegacyDisputeIntake(bank, clock);
            case "new" -> new DisputeIntake(bank, clock);
            default -> throw new IllegalArgumentException("intake.impl must be legacy or new, not " + impl);
        };
    }

    public static IntakeValidator fromSystemProperty(BankLookup bank, Clock clock) {
        return create(System.getProperty(PROPERTY, "legacy"), bank, clock);
    }

    public static String selected() {
        return System.getProperty(PROPERTY, "legacy");
    }
}
