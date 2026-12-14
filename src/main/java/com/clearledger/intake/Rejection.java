package com.clearledger.intake;

/** Why an intake request was turned away. See labs/day1/INTAKE_SPEC.md. */
public enum Rejection {
    /** R1: the transaction does not exist. */
    TXN_NOT_FOUND,
    /** R2: the transaction belongs to another customer. */
    NOT_OWNER,
    /** R3: the disputed amount is zero or negative. */
    AMOUNT_NOT_POSITIVE,
    /** R4: the disputed amount is more than the transaction amount. */
    AMOUNT_EXCEEDS_TXN,
    /** R5: the category is not one of the eight DRP-2026 codes. */
    UNKNOWN_CATEGORY,
    /** R7: the transaction already has a dispute that is not finished. */
    DUPLICATE_OPEN
}
