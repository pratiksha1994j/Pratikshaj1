package com.clearledger.intake;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Lab 1.3T (Testers): acceptance tests for dispute intake, written from the spec only.
 *
 * <p>The same tests run against either intake. By default they test the client's CURRENT
 * intake (LegacyDisputeIntake). Every failing test is a finding: log it in
 * labs/day1/findings_log.md.</p>
 * <pre>
 *   ./lab test IntakeAcceptanceTest                     (client's current intake)
 *   ./lab test IntakeAcceptanceTest -Dintake.impl=new   (the developers' new intake, Lab 1.4)
 * </pre>
 *
 * <p>Two tests are written for you. Use Claude Code to turn your test plan
 * (labs/day1/test_plan.md) into more tests like these. Name each test after the rule it checks.</p>
 */
@Tag("lab")
class IntakeAcceptanceTest {

    private SeedBank bank;
    private IntakeValidator intake;

    @BeforeEach
    void setUp() {
        bank = IntakeFixtures.bank();
        intake = Intakes.fromSystemProperty(bank, IntakeFixtures.TODAY);
    }

    @Test
    @DisplayName("R2: a customer cannot dispute another customer's transaction")
    void notOwner() {
        IntakeResult r = intake.validate(IntakeRequest.of("CUST-1002", "TXN-5001", "DUPL", 2499));

        assertFalse(r.accepted());
        assertEquals(List.of(Rejection.NOT_OWNER), r.rejections());
    }

    @Test
    @DisplayName("R8: 1,85,000 in time goes to the Operations Manager")
    void routeMidAmount() {
        IntakeResult r = intake.validate(IntakeRequest.of("CUST-1003", "TXN-5006", "UNAUTH", 185000));

        assertEquals(Route.OPERATIONS_MANAGER, r.route());
    }

    // TODO Lab 1.3T: add tests from your test plan here with Claude Code.
}
