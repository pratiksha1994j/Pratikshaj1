package com.clearledger.intake;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;

import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * An in-memory bank built from data/bank/transactions.json. Tests use it so they run
 * without the simulator and always see the same data. Add disputes with {@link #addDispute}.
 */
public final class SeedBank implements BankLookup {

    private final Map<String, Txn> txns = new LinkedHashMap<>();
    private final List<ExistingDispute> disputes = new ArrayList<>();

    public SeedBank() {
        this(Config.DATA_DIR.resolve("bank").resolve("transactions.json"));
    }

    public SeedBank(Path transactionsFile) {
        List<Map<String, Object>> rows = Json.parseList(transactionsFile);
        for (Map<String, Object> r : rows) {
            Txn t = new Txn(
                    (String) r.get("txn_id"),
                    (String) r.get("customer_id"),
                    OffsetDateTime.parse((String) r.get("date")),
                    ((Number) r.get("amount")).doubleValue(),
                    (String) r.get("channel"),
                    (String) r.get("status"));
            txns.put(t.txnId(), t);
        }
    }

    /** Adds a transaction (or replaces one with the same id). Handy for edge cases. */
    public SeedBank addTransaction(Txn txn) {
        txns.put(txn.txnId(), txn);
        return this;
    }

    /** Records an existing dispute on a transaction, with a status such as open or closed. */
    public SeedBank addDispute(String txnId, String status) {
        disputes.add(new ExistingDispute("DSP-SEED-" + (disputes.size() + 1), txnId, status));
        return this;
    }

    public List<Txn> transactions() {
        return List.copyOf(txns.values());
    }

    @Override
    public Optional<Txn> transaction(String txnId) {
        return Optional.ofNullable(txns.get(txnId));
    }

    @Override
    public List<ExistingDispute> disputesOnTransaction(String txnId) {
        return disputes.stream().filter(d -> d.txnId().equals(txnId)).toList();
    }
}
