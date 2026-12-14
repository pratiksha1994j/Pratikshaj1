package com.clearledger.intake;

import java.time.OffsetDateTime;

/** The parts of a bank transaction that intake needs. */
public record Txn(String txnId, String customerId, OffsetDateTime date, double amount,
                  String channel, String status) {
}
