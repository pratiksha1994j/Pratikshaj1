package com.clearledger.intake;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/** Shared test data for the Day 1 intake labs. "Today" is Monday 14 Dec 2026, 10:00 India time. */
public final class IntakeFixtures {

    public static final OffsetDateTime NOW = OffsetDateTime.of(2026, 12, 14, 10, 0, 0, 0, ZoneOffset.ofHoursMinutes(5, 30));
    public static final Clock TODAY = Clock.fixed(NOW.toInstant(), Drp2026.BANK_ZONE);

    private IntakeFixtures() {}

    /** A fresh bank with the 25 seed transactions and no disputes. */
    public static SeedBank bank() {
        return new SeedBank();
    }

    /** A clock set to this many days after {@link #NOW}. */
    public static Clock daysAfterToday(long days) {
        return Clock.fixed(NOW.plusDays(days).toInstant(), Drp2026.BANK_ZONE);
    }

    /** A test transaction for CUST-TEST made the given number of days before today. */
    public static Txn txnDaysAgo(String txnId, long daysAgo, String channel, double amount) {
        return new Txn(txnId, "CUST-TEST", NOW.minusDays(daysAgo), amount, channel, "settled");
    }
}
