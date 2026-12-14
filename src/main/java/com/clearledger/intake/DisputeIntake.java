package com.clearledger.intake;

import java.time.Clock;

/**
 * The NEW dispute intake you are building for ClearLedger (Lab 1.3D, Developers).
 *
 * <p>Build it with Claude Code, test first, from labs/day1/INTAKE_SPEC.md:</p>
 * <ol>
 *   <li>Ask Claude Code to read the spec and this class, then to plan (plan mode, Shift+Tab).</li>
 *   <li>Have it write failing JUnit tests in DisputeIntakeSpecTest, one rule at a time.</li>
 *   <li>Make them pass with the smallest change. Review every diff before you accept it.</li>
 * </ol>
 * Run the tests with: {@code ./lab test DisputeIntakeSpecTest}
 */
public final class DisputeIntake implements IntakeValidator {

    private final BankLookup bank;
    private final Clock clock;

    public DisputeIntake(BankLookup bank, Clock clock) {
        this.bank = bank;
        this.clock = clock;
    }

    @Override
    public IntakeResult validate(IntakeRequest request) {
        // TODO Lab 1.3D: implement rules R1 to R9 from labs/day1/INTAKE_SPEC.md.
        throw new UnsupportedOperationException("DisputeIntake is not built yet (Lab 1.3D)");
    }
}
