package com.clearledger.labs.day2;

import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

/** Shared data loading for Day 2. */
public final class Common {

    public static final List<String> CATEGORIES =
            List.of("UNAUTH", "DUPL", "ATM_FAIL", "UPI_FAIL", "NOT_RECV", "AMT_ERR", "LOST_STOLEN", "OTHER");
    public static final List<String> PRIORITIES = List.of("P1", "P2", "P3");

    private Common() {}

    /** One customer complaint from data/disputes/dispute_tickets.jsonl, with its golden label. */
    public record Ticket(@JsonProperty("ticket_id") String ticketId, String text, String label, String priority) {}

    public static List<Ticket> loadTickets() {
        return Json.readJsonl(Config.DATA_DIR.resolve("disputes").resolve("dispute_tickets.jsonl"), Ticket.class);
    }
}
