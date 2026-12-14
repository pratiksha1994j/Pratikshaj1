package com.clearledger.intake;

import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ClearLedger's CURRENT dispute intake, written by the bank's own team in 2024.
 *
 * <p>Training note: this is the client's code. Treat it as a black box that you test
 * against labs/day1/INTAKE_SPEC.md. Do not fix it: in a real engagement you would
 * report the defects to the client, not quietly change their production code.</p>
 */
public final class LegacyDisputeIntake implements IntakeValidator {

    private static final int DISPUTE_WINDOW_DAYS = 120;
    private static final double ANALYST_LIMIT = 25_000;
    private static final double MANAGER_LIMIT = 200_000;

    private final BankLookup bank;
    private final Clock clock;

    public LegacyDisputeIntake(BankLookup bank, Clock clock) {
        this.bank = bank;
        this.clock = clock;
    }

    @Override
    public IntakeResult validate(IntakeRequest req) {
        Optional<Txn> found = bank.transaction(req.txnId());
        if (found.isEmpty()) {
            return IntakeResult.rejected(List.of(Rejection.TXN_NOT_FOUND));
        }
        Txn txn = found.get();

        List<Rejection> reasons = new ArrayList<>();
        if (!txn.customerId().equals(req.customerId())) {
            reasons.add(Rejection.NOT_OWNER);
        }
        if (req.amount() < 0) {
            reasons.add(Rejection.AMOUNT_NOT_POSITIVE);
        }
        if (req.amount() > txn.amount()) {
            reasons.add(Rejection.AMOUNT_EXCEEDS_TXN);
        }
        if (req.category() == null || !Drp2026.CATEGORIES.contains(req.category())) {
            reasons.add(Rejection.UNKNOWN_CATEGORY);
        }
        boolean alreadyOpen = bank.disputesOnTransaction(txn.txnId()).stream()
                .anyMatch(d -> "open".equals(d.status()));
        if (alreadyOpen) {
            reasons.add(Rejection.DUPLICATE_OPEN);
        }
        if (!reasons.isEmpty()) {
            return IntakeResult.rejected(reasons);
        }

        LocalDate txnDay = txn.date().atZoneSameInstant(Drp2026.BANK_ZONE).toLocalDate();
        LocalDate today = LocalDate.now(clock.withZone(Drp2026.BANK_ZONE));
        long age = ChronoUnit.DAYS.between(txnDay, today);
        boolean outOfTime = !(age < DISPUTE_WINDOW_DAYS);

        Route route;
        if (req.amount() < ANALYST_LIMIT) {
            route = Route.DISPUTE_ANALYST;
        } else if (req.amount() <= MANAGER_LIMIT) {
            route = Route.OPERATIONS_MANAGER;
        } else {
            route = Route.HEAD_OF_OPS_AND_FRU;
        }
        if (outOfTime) {
            route = route.atLeast(Route.OPERATIONS_MANAGER);
        }

        boolean creditCategory = switch (req.category()) {
            case "UNAUTH", "DUPL", "NOT_RECV" -> true;
            default -> false;
        };
        boolean provisionalCredit = creditCategory && req.amount() <= ANALYST_LIMIT && !outOfTime;

        return IntakeResult.accepted(outOfTime, route, provisionalCredit);
    }
}
