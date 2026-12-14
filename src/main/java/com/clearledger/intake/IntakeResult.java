package com.clearledger.intake;

import java.util.List;

/**
 * The decision for one intake request.
 *
 * @param accepted          true when the dispute can be logged
 * @param rejections        empty when accepted; otherwise every reason that applies, in spec order
 * @param outOfTime         true when raised after the channel's time limit (DRP-2026 section 3)
 * @param route             who approves the resolution; null when rejected
 * @param provisionalCredit true when the customer gets provisional credit (DRP-2026 section 4)
 */
public record IntakeResult(boolean accepted, List<Rejection> rejections, boolean outOfTime,
                           Route route, boolean provisionalCredit) {

    public IntakeResult {
        rejections = List.copyOf(rejections);
    }

    public static IntakeResult rejected(List<Rejection> reasons) {
        if (reasons.isEmpty()) {
            throw new IllegalArgumentException("a rejection needs at least one reason");
        }
        return new IntakeResult(false, reasons, false, null, false);
    }

    public static IntakeResult accepted(boolean outOfTime, Route route, boolean provisionalCredit) {
        return new IntakeResult(true, List.of(), outOfTime, route, provisionalCredit);
    }

    public boolean rejectedFor(Rejection reason) {
        return rejections.contains(reason);
    }
}
