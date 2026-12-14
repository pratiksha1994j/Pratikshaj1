"""In-memory data store for the ClearLedger Bank simulator.

Data is loaded from data/bank/*.json. Every write stays in memory, so restarting
the API (or calling reset()) brings the bank back to its seed state.
"""
from __future__ import annotations

import copy
import json
import threading
from datetime import datetime, timezone
from pathlib import Path

DATA_DIR = Path(__file__).resolve().parent.parent / "data" / "bank"

_lock = threading.Lock()
_db: dict[str, list[dict]] = {}


def _load() -> dict[str, list[dict]]:
    out = {}
    for name in ("customers", "accounts", "cards", "transactions", "disputes"):
        out[name] = json.loads((DATA_DIR / f"{name}.json").read_text(encoding="utf-8"))
    return out


def reset() -> None:
    """Reload seed data. Tests call this to start from a known state."""
    global _db
    with _lock:
        _db = _load()


def _table(name: str) -> list[dict]:
    if not _db:
        reset()
    return _db[name]


def _find(table: str, key: str, value: str) -> dict | None:
    for row in _table(table):
        if row.get(key) == value:
            return row
    return None


def get_customer(customer_id: str) -> dict | None:
    return copy.deepcopy(_find("customers", "customer_id", customer_id))


def get_account(account_id: str) -> dict | None:
    return copy.deepcopy(_find("accounts", "account_id", account_id))


def accounts_for_customer(customer_id: str) -> list[dict]:
    return [copy.deepcopy(a) for a in _table("accounts") if a["customer_id"] == customer_id]


def list_transactions(account_id: str, limit: int = 20) -> list[dict]:
    rows = [t for t in _table("transactions") if t["account_id"] == account_id]
    rows.sort(key=lambda t: t["date"], reverse=True)
    return copy.deepcopy(rows[:limit])


def get_transaction(txn_id: str) -> dict | None:
    return copy.deepcopy(_find("transactions", "txn_id", txn_id))


def get_card(card_id: str) -> dict | None:
    return copy.deepcopy(_find("cards", "card_id", card_id))


def cards_for_customer(customer_id: str) -> list[dict]:
    return [copy.deepcopy(c) for c in _table("cards") if c["customer_id"] == customer_id]


def freeze_card(card_id: str, reason: str) -> dict | None:
    with _lock:
        card = _find("cards", "card_id", card_id)
        if card is None:
            return None
        card["status"] = "frozen"
        card["freeze_reason"] = reason
        card["frozen_at"] = datetime.now(timezone.utc).isoformat()
        return copy.deepcopy(card)


def create_dispute(payload: dict, idempotency_key: str | None = None) -> tuple[dict, bool]:
    """Create a dispute. Returns (dispute, created).

    SEEDED GAP (Day 3): the idempotency_key argument is accepted but ignored,
    so a retried request creates a second dispute for the same transaction.
    """
    with _lock:
        disputes = _table("disputes")
        dispute = {
            "dispute_id": f"DSP-{9001 + len(disputes)}",
            "txn_id": payload["txn_id"],
            "customer_id": payload["customer_id"],
            "category": payload["category"],
            "amount": payload["amount"],
            "description": payload.get("description", ""),
            "status": "open",
            "created_at": datetime.now(timezone.utc).isoformat(),
        }
        disputes.append(dispute)
        return copy.deepcopy(dispute), True


def get_dispute(dispute_id: str) -> dict | None:
    return copy.deepcopy(_find("disputes", "dispute_id", dispute_id))


def list_disputes(customer_id: str | None = None) -> list[dict]:
    rows = _table("disputes")
    if customer_id:
        rows = [d for d in rows if d["customer_id"] == customer_id]
    return copy.deepcopy(rows)
