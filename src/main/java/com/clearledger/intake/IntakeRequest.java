package com.clearledger.intake;

/**
 * A dispute that a customer (or a branch agent for them) wants to raise.
 *
 * @param customerId  who is raising it, for example CUST-1001
 * @param txnId       the transaction being disputed, for example TXN-5001
 * @param category    one of the DRP-2026 section 2 codes, for example DUPL
 * @param amount      the disputed amount in INR (can be less than the transaction amount)
 * @param description free text from the customer
 */
public record IntakeRequest(String customerId, String txnId, String category, double amount, String description) {

    public static IntakeRequest of(String customerId, String txnId, String category, double amount) {
        return new IntakeRequest(customerId, txnId, category, amount, "");
    }
}
