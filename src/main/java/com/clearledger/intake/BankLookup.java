package com.clearledger.intake;

import java.util.List;
import java.util.Optional;

/** What intake reads from the bank. SeedBank answers from the seed files; LiveBank calls the simulator. */
public interface BankLookup {

    Optional<Txn> transaction(String txnId);

    List<ExistingDispute> disputesOnTransaction(String txnId);
}
