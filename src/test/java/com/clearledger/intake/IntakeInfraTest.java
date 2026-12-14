package com.clearledger.intake;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Checks the lab plumbing (not the intake rules). Runs with every ./lab test. */
class IntakeInfraTest {

    @Test
    void seedBankLoadsAllTransactions() {
        assertEquals(25, IntakeFixtures.bank().transactions().size());
    }

    @Test
    void seedBankRecordsDisputes() {
        SeedBank bank = IntakeFixtures.bank().addDispute("TXN-5001", "open");
        assertEquals(1, bank.disputesOnTransaction("TXN-5001").size());
        assertTrue(bank.disputesOnTransaction("TXN-5002").isEmpty());
    }

    @Test
    void factoryPicksTheIntake() {
        SeedBank bank = IntakeFixtures.bank();
        assertInstanceOf(LegacyDisputeIntake.class, Intakes.create("legacy", bank, IntakeFixtures.TODAY));
        assertInstanceOf(DisputeIntake.class, Intakes.create("new", bank, IntakeFixtures.TODAY));
    }
}
