package com.clearledger.intake;

import com.clearledger.fde.BankClient;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Reads transactions and disputes from the running bank simulator (./bank start). */
public final class LiveBank implements BankLookup {

    @Override
    public Optional<Txn> transaction(String txnId) {
        try {
            Map<String, Object> r = BankClient.getTransaction(txnId);
            return Optional.of(new Txn(
                    (String) r.get("txn_id"),
                    (String) r.get("customer_id"),
                    OffsetDateTime.parse((String) r.get("date")),
                    ((Number) r.get("amount")).doubleValue(),
                    (String) r.get("channel"),
                    (String) r.get("status")));
        } catch (BankClient.BankException e) {
            if (e.status == 404) {
                return Optional.empty();
            }
            throw e;
        }
    }

    @Override
    public List<ExistingDispute> disputesOnTransaction(String txnId) {
        return BankClient.listDisputes(null).stream()
                .filter(d -> txnId.equals(d.get("txn_id")))
                .map(d -> new ExistingDispute((String) d.get("dispute_id"), txnId, (String) d.get("status")))
                .toList();
    }
}
