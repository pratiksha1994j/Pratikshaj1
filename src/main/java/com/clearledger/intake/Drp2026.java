package com.clearledger.intake;

import java.time.ZoneId;
import java.util.Set;

/** Facts from the ClearLedger Dispute Resolution Policy that both intakes share. */
public final class Drp2026 {

    /** The eight category codes in DRP-2026 section 2. */
    public static final Set<String> CATEGORIES =
            Set.of("UNAUTH", "DUPL", "ATM_FAIL", "UPI_FAIL", "NOT_RECV", "AMT_ERR", "LOST_STOLEN", "OTHER");

    /** ClearLedger counts days on the India calendar. */
    public static final ZoneId BANK_ZONE = ZoneId.of("Asia/Kolkata");

    private Drp2026() {}
}
