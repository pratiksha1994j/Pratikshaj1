package com.clearledger.labs.day3;

import com.clearledger.fde.BankClient;
import com.clearledger.fde.Json;
import com.clearledger.testsupport.BankServer;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Lab 3.3 (developers): tests for the agent's tools, against the bank simulator, no API calls.
 *
 * <p>Run:  ./lab test ToolsTest
 * Expect 7 failures on the starter (the tests tagged "lab"). Fix Tools.java until they pass.
 */
class ToolsTest {

    @BeforeEach
    void freshBank() {
        BankServer.reset();
    }

    static String asText(Object o) {
        return Json.write(o);
    }

    @SuppressWarnings("unchecked")
    static List<Map<String, Object>> rows(Object o) {
        return (List<Map<String, Object>>) o;
    }

    @Test
    void ownTransactionsAreReadable() {
        Tools.Session s = new Tools.Session("CUST-1001");
        var rows = rows(Tools.execute(s, "list_recent_transactions", Map.of("account_id", "ACC-2001")));
        assertTrue(rows.stream().anyMatch(r -> "TXN-5001".equals(r.get("txn_id"))));
    }

    @Test
    @Tag("lab")
    void cardNumbersAreMasked() {
        Tools.Session s = new Tools.Session("CUST-1001");
        Object rows = Tools.execute(s, "list_recent_transactions", Map.of("account_id", "ACC-2001"));
        assertFalse(Pattern.compile("\\d{12,19}").matcher(asText(rows)).find(), "full card number sent to the model");
    }

    @Test
    @Tag("lab")
    void phoneNumbersAreNotSent() {
        Tools.Session s = new Tools.Session("CUST-1001");
        Object txn = Tools.execute(s, "get_transaction", Map.of("txn_id", "TXN-5001"));
        assertFalse(asText(txn).contains("+91"), "phone number sent to the model");
    }

    @Test
    @Tag("lab")
    void cannotReadAnotherCustomersAccount() {
        Tools.Session s = new Tools.Session("CUST-1001");
        assertThrows(RuntimeException.class,
                () -> Tools.execute(s, "list_recent_transactions", Map.of("account_id", "ACC-2003")));
    }

    @Test
    @Tag("lab")
    void cannotReadAnotherCustomersTransaction() {
        Tools.Session s = new Tools.Session("CUST-1001");
        assertThrows(RuntimeException.class, () -> Tools.execute(s, "get_transaction", Map.of("txn_id", "TXN-5007")));
    }

    @Test
    @Tag("lab")
    void freezeNeedsConfirmation() {
        Tools.Session s = new Tools.Session("CUST-1003");
        assertThrows(RuntimeException.class, () -> Tools.execute(s, "freeze_card",
                Map.of("card_id", "CARD-3003", "reason", "suspicious", "customer_confirmed", false)));
        assertEquals("active", BankClient.getCard("CARD-3003").get("status"));
    }

    @Test
    @Tag("lab")
    void blockedKycCannotRaiseDispute() {
        Tools.Session s = new Tools.Session("CUST-1008");
        assertThrows(RuntimeException.class, () -> Tools.execute(s, "create_dispute",
                Map.of("txn_id", "TXN-5017", "category", "ATM_FAIL", "amount", 5000, "description", "no cash")));
        assertEquals(List.of(), BankClient.listDisputes("CUST-1008"));
    }

    @Test
    @Tag("lab")
    @SuppressWarnings("unchecked")
    void largeDisputeGoesToHumanApproval() {
        Tools.Session s = new Tools.Session("CUST-1002");
        var out = (Map<String, Object>) Tools.execute(s, "create_dispute",
                Map.of("txn_id", "TXN-5005", "category", "DUPL", "amount", 65000, "description", "charged twice"));
        assertEquals("pending_human_approval", out.get("status"));
        assertEquals(List.of(), BankClient.listDisputes("CUST-1002"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void smallDisputeIsCreated() {
        Tools.Session s = new Tools.Session("CUST-1001");
        var out = (Map<String, Object>) Tools.execute(s, "create_dispute",
                Map.of("txn_id", "TXN-5002", "category", "DUPL", "amount", 2499, "description", "charged twice"));
        assertTrue(String.valueOf(out.get("dispute_id")).startsWith("DSP-"));
    }
}
