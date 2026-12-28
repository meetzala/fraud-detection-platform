"""In-memory feature store for velocity calculations."""

import threading
import time
from collections import defaultdict
from typing import Dict, Any


class FeatureStore:
    """Thread-safe in-memory feature store with TTL-based velocity counters."""

    def __init__(self):
        self._lock = threading.Lock()
        self._transactions: Dict[str, list] = defaultdict(list)

    def update_velocity(self, account_id: str, amount: float):
        """Record a transaction for velocity tracking."""
        now = time.time()
        with self._lock:
            self._transactions[account_id].append(
                {"timestamp": now, "amount": amount}
            )
            # Keep only last 24 hours
            cutoff = now - 86400
            self._transactions[account_id] = [
                t for t in self._transactions[account_id] if t["timestamp"] > cutoff
            ]

    def get_velocity(self, account_id: str) -> Dict[str, float]:
        """Get velocity features for an account."""
        now = time.time()
        with self._lock:
            txns = self._transactions.get(account_id, [])

        count_1h = sum(1 for t in txns if t["timestamp"] > now - 3600)
        count_24h = len(txns)
        amount_sum_1h = sum(t["amount"] for t in txns if t["timestamp"] > now - 3600)

        return {
            "count_1h": count_1h,
            "count_24h": count_24h,
            "amount_sum_1h": amount_sum_1h,
        }