# ClearLedger Bank: Fraud and Chargeback Policy (FCB-2026)

> Synthetic training document. ClearLedger Bank is fictional.

## 1. Red flags for unauthorized activity
- Transactions in a country the customer has never transacted in, especially between 00:00 and 05:00 local time.
- Several high-value online transactions within 30 minutes.
- RTGS or NEFT transfers to a beneficiary added less than 24 hours earlier.

## 2. Immediate actions
- If a red flag is confirmed by the customer, freeze the card (Card Services Policy, section 1) and open an UNAUTH dispute.
- Transfers by RTGS or NEFT that the customer did not initiate must be escalated to the Fraud Risk Unit within 2 hours.

## 3. Customer liability for unauthorized transactions
| When the customer reports | Customer liability |
|---|---|
| Within 3 working days | Zero |
| 4 to 7 working days | Up to INR 10,000 per transaction |
| After 7 working days | As per the bank's board-approved policy, decided case by case |

## 4. Chargebacks
- The bank raises a chargeback with the card network for NOT_RECV, DUPL and AMT_ERR disputes on card transactions.
- The merchant has 30 days to respond to a chargeback.
