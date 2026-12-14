package com.clearledger.smoke;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.clearledger.fde.BankClient;
import com.clearledger.fde.Config;
import com.clearledger.fde.Json;
import com.clearledger.testsupport.BankServer;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Smoke tests for the lab environment. These pass on a fresh checkout, no API calls.  Run: mvn test */
class SmokeTest {

    @BeforeEach
    void freshBank() {
        BankServer.reset();
    }

    @Test
    void bankHealth() {
        assertEquals("ok", BankClient.health().get("status"));
    }

    @Test
    void seedDataCounts() {
        assertTrue(BankClient.listTransactions("ACC-2001", 50).size() >= 3);
        assertEquals("blocked", BankClient.getCustomer("CUST-1008").get("kyc_status"));
    }

    @Test
    void disputeRoundTrip() {
        Map<String, Object> d = BankClient.createDispute("TXN-5002", "CUST-1001", "DUPL", 2499, "smoke", null);
        assertEquals(d.get("dispute_id"), BankClient.getDispute((String) d.get("dispute_id")).get("dispute_id"));
    }

    @Test
    void resetClearsDisputes() {
        BankClient.createDispute("TXN-5002", "CUST-1001", "DUPL", 2499, "", null);
        BankClient.reset();
        assertTrue(BankClient.listDisputes(null).isEmpty());
    }

    @Test
    void goldenFilesParse() {
        for (String name : List.of("policy_qa_golden.jsonl", "judge_calibration.jsonl", "agent_scenarios.jsonl")) {
            assertFalse(Json.readJsonl(Config.DATA_DIR.resolve("golden").resolve(name)).isEmpty(), name);
        }
    }

    @Test
    void uiPageServes() {
        assertTrue(BankClient.getText("/ui").contains("Dispute Desk"));
    }
}
