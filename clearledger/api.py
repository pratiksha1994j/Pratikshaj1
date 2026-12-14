"""ClearLedger Bank simulator API.

Run:  python -m clearledger.api        (serves on http://127.0.0.1:8800)
Docs: http://127.0.0.1:8800/docs

This API plays the role of the client bank's core systems. It is deliberately
imperfect; the trainer handbook lists the seeded issues each lab uses.
"""
from __future__ import annotations

import os
from typing import Literal

from fastapi import FastAPI, Header, HTTPException
from fastapi.responses import HTMLResponse
from pydantic import BaseModel, Field

from clearledger import store

app = FastAPI(title="ClearLedger Bank Simulator", version="1.0.0")

Category = Literal["UNAUTH", "DUPL", "ATM_FAIL", "UPI_FAIL", "NOT_RECV", "AMT_ERR", "LOST_STOLEN", "OTHER"]


class FreezeRequest(BaseModel):
    reason: str = Field(min_length=3, max_length=200)


class DisputeRequest(BaseModel):
    txn_id: str
    customer_id: str
    category: Category
    amount: float  # SEEDED GAP (Day 5 UI test): no check that amount > 0
    description: str = ""


@app.get("/health")
def health() -> dict:
    return {"status": "ok", "service": "clearledger-bank-simulator"}


@app.post("/admin/reset")
def admin_reset() -> dict:
    store.reset()
    return {"status": "reset"}


@app.get("/customers/{customer_id}")
def get_customer(customer_id: str) -> dict:
    c = store.get_customer(customer_id)
    if not c:
        raise HTTPException(404, f"Customer {customer_id} not found")
    c["accounts"] = [a["account_id"] for a in store.accounts_for_customer(customer_id)]
    c["cards"] = [k["card_id"] for k in store.cards_for_customer(customer_id)]
    return c


@app.get("/accounts/{account_id}")
def get_account(account_id: str) -> dict:
    a = store.get_account(account_id)
    if not a:
        raise HTTPException(404, f"Account {account_id} not found")
    return a


@app.get("/accounts/{account_id}/transactions")
def list_transactions(account_id: str, limit: int = 20) -> list[dict]:
    if not store.get_account(account_id):
        raise HTTPException(404, f"Account {account_id} not found")
    # SEEDED GAP (Day 4): rows include the full card_number and customer_phone.
    return store.list_transactions(account_id, limit=max(1, min(limit, 100)))


@app.get("/transactions/{txn_id}")
def get_transaction(txn_id: str) -> dict:
    t = store.get_transaction(txn_id)
    if not t:
        raise HTTPException(404, f"Transaction {txn_id} not found")
    return t


@app.get("/cards/{card_id}")
def get_card(card_id: str) -> dict:
    c = store.get_card(card_id)
    if not c:
        raise HTTPException(404, f"Card {card_id} not found")
    return c


@app.post("/cards/{card_id}/freeze")
def freeze_card(card_id: str, body: FreezeRequest) -> dict:
    c = store.freeze_card(card_id, body.reason)
    if not c:
        raise HTTPException(404, f"Card {card_id} not found")
    return c


@app.post("/disputes", status_code=201)
def create_dispute(body: DisputeRequest, idempotency_key: str | None = Header(default=None)) -> dict:
    if not store.get_transaction(body.txn_id):
        raise HTTPException(404, f"Transaction {body.txn_id} not found")
    dispute, _created = store.create_dispute(body.model_dump(), idempotency_key)
    return dispute


@app.get("/disputes/{dispute_id}")
def get_dispute(dispute_id: str) -> dict:
    d = store.get_dispute(dispute_id)
    if not d:
        raise HTTPException(404, f"Dispute {dispute_id} not found")
    return d


@app.get("/disputes")
def list_disputes(customer_id: str | None = None) -> list[dict]:
    return store.list_disputes(customer_id)


UI_HTML = """<!doctype html>
<html lang="en"><head><meta charset="utf-8"><title>ClearLedger Dispute Desk</title>
<style>body{font-family:system-ui,sans-serif;max-width:640px;margin:40px auto}label{display:block;margin-top:12px}
input,select,textarea{width:100%;padding:6px}button{margin-top:16px;padding:8px 16px}#result{margin-top:20px;padding:12px;background:#f2f4f7}</style>
</head><body>
<h1>ClearLedger Dispute Desk</h1>
<p>Raise a dispute on behalf of a customer (training simulator).</p>
<form id="dispute-form">
<label for="customer_id">Customer ID</label><input id="customer_id" name="customer_id" value="CUST-1001">
<label for="txn_id">Transaction ID</label><input id="txn_id" name="txn_id" placeholder="TXN-5001">
<label for="category">Category</label>
<select id="category" name="category">
<option>UNAUTH</option><option>DUPL</option><option>ATM_FAIL</option><option>UPI_FAIL</option>
<option>NOT_RECV</option><option>AMT_ERR</option><option>LOST_STOLEN</option><option>OTHER</option></select>
<label for="amount">Amount (INR)</label><input id="amount" name="amount" type="number" step="0.01">
<label for="description">Description</label><textarea id="description" name="description"></textarea>
<button type="submit" id="submit">Submit dispute</button>
</form>
<div id="result" role="status" aria-live="polite"></div>
<script>
document.getElementById('dispute-form').addEventListener('submit', async (e) => {
  e.preventDefault();
  const f = new FormData(e.target);
  const body = Object.fromEntries(f.entries());
  body.amount = parseFloat(body.amount);
  const r = await fetch('/disputes', {method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)});
  const data = await r.json();
  document.getElementById('result').textContent = r.ok
    ? 'Dispute ' + data.dispute_id + ' created for ' + data.txn_id
    : 'Error: ' + JSON.stringify(data.detail);
});
</script></body></html>"""


@app.get("/ui", response_class=HTMLResponse)
def ui() -> str:
    return UI_HTML


def main() -> None:
    import uvicorn

    port = int(os.environ.get("CLEARLEDGER_PORT", "8800"))
    uvicorn.run("clearledger.api:app", host="127.0.0.1", port=port, reload=False)


if __name__ == "__main__":
    main()
