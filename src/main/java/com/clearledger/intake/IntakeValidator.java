package com.clearledger.intake;

/** Anything that can decide whether a dispute may be raised. Both intakes implement it. */
public interface IntakeValidator {

    IntakeResult validate(IntakeRequest request);
}
