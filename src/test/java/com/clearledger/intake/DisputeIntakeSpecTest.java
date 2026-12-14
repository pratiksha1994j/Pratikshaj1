package com.clearledger.intake;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 1.3D (Developers): the spec, as tests, for the NEW DisputeIntake.
 *
 * <p>Two tests are written for you. Use Claude Code to add the rest, ONE RULE AT A TIME,
 * from labs/day1/INTAKE_SPEC.md: write the test, watch it fail, then make it pass.</p>
 *
 * <p>Run: {@code ./lab test DisputeIntakeSpecTest}</p>
 *
 * <p>TODO (one or more tests each): R2 NOT_OWNER, R3 zero and negative amounts, R4 amount above the
 * transaction, R5 unknown or lower-case category, several reasons at once, R7 open, under_review and
 * closed disputes, R6 the day-120 boundary for cards and the 30 and 15 day limits, R8 the 25,000 and
 * 2,00,000 boundaries and out-of-time routing, R9 provisional credit.</p>
 */
@Tag("lab")
class DisputeIntakeSpecTest {

    private SeedBank bank;
    private DisputeIntake intake;

    @BeforeEach
    void setUp() {
        bank = IntakeFixtures.bank();
        intake = new DisputeIntake(bank, IntakeFixtures.TODAY);
    }

    @Test
    @DisplayName("R1: a transaction that does not exist is rejected with TXN_NOT_FOUND only")
    void unknownTransaction() {
        IntakeResult r = intake.validate(IntakeRequest.of("CUST-1001", "TXN-9999", "DUPL", 100));

        assertFalse(r.accepted());
        assertEquals(List.of(Rejection.TXN_NOT_FOUND), r.rejections());
    }

    @Test
    @DisplayName("Worked example: a duplicate card charge in time goes to an analyst with credit")
    void duplicateChargeInTime() {
        IntakeResult r = intake.validate(IntakeRequest.of("CUST-1001", "TXN-5002", "DUPL", 2499));

        assertTrue(r.accepted());
        assertFalse(r.outOfTime());
        assertEquals(Route.DISPUTE_ANALYST, r.route());
        assertTrue(r.provisionalCredit());
    }

    // TODO Lab 1.3D: add the rest of the spec here with Claude Code.
}
