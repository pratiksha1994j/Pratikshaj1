# ClearLedger Bank: Dispute Resolution Policy (DRP-2026)

> Synthetic training document. ClearLedger Bank is fictional. Not a statement of any regulator's rules.

## 1. Scope
This policy covers disputes raised by retail, premium and SME customers on card, UPI, ATM, NEFT and RTGS transactions posted to a ClearLedger account.

## 2. Dispute categories
| Code | Category | Typical example |
|---|---|---|
| UNAUTH | Unauthorized transaction | Customer did not make or approve the payment |
| DUPL | Duplicate charge | Same merchant, same amount, charged twice within 10 minutes |
| ATM_FAIL | Failed ATM withdrawal | Account debited, cash not dispensed |
| UPI_FAIL | Failed UPI transfer | Account debited, beneficiary not credited |
| NOT_RECV | Goods or services not received | Merchant did not deliver or service was cancelled |
| AMT_ERR | Incorrect amount | Charged amount differs from the agreed amount |
| LOST_STOLEN | Lost or stolen card | Card missing; may include unauthorized use |
| OTHER | Other | Anything that fits none of the above |

## 3. Time limits for raising a dispute
- Card disputes must be raised within 120 days of the transaction date.
- UPI and ATM failed transactions must be raised within 30 days.
- NEFT and RTGS disputes must be raised within 15 days.
- Disputes raised after these limits are logged but marked "out of time" and routed to the Operations Manager.

## 4. Provisional credit
- For UNAUTH and DUPL disputes up to INR 25,000, the customer receives provisional credit within 5 business days while the investigation runs.
- Provisional credit is not given for NOT_RECV disputes until the merchant has had 15 days to respond.
- Provisional credit is reversed if the investigation finds the transaction was genuine; the customer must be informed 3 business days before the reversal.

## 5. Resolution authority
| Disputed amount (INR) | Who may approve the resolution |
|---|---|
| Up to 25,000 | Dispute Analyst (automated recommendation allowed) |
| 25,001 to 2,00,000 | Operations Manager |
| Above 2,00,000 | Head of Operations and Fraud Risk Unit jointly |

## 6. Turnaround time
- DUPL and AMT_ERR: resolve within 10 business days.
- UNAUTH and LOST_STOLEN: resolve within 30 calendar days.
- NOT_RECV: resolve within 45 calendar days (chargeback cycle).

## 7. Evidence required
- UNAUTH: customer declaration and confirmation that the card or credentials were not shared.
- NOT_RECV: order confirmation and any correspondence with the merchant.
- AMT_ERR: receipt or invoice showing the agreed amount.

## 8. Communication
Every dispute must receive an acknowledgement with a dispute reference number within 1 business day. See the Customer Communication Standards.
