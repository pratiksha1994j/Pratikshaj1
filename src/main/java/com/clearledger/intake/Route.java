package com.clearledger.intake;

/** Who may approve the resolution (DRP-2026 section 5), lowest authority first. */
public enum Route {
    DISPUTE_ANALYST,
    OPERATIONS_MANAGER,
    HEAD_OF_OPS_AND_FRU;

    /** The higher of two routes. */
    public Route atLeast(Route other) {
        return this.ordinal() >= other.ordinal() ? this : other;
    }
}
