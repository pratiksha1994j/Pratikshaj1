package com.clearledger.intake;

/** A dispute that is already on file for a transaction. */
public record ExistingDispute(String disputeId, String txnId, String status) {
}
