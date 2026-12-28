"""Online fraud detection model — simple heuristic scoring."""

import threading
from typing import Dict, Any


class OnlineFraudModel:
    """Simple rule-based fraud scoring model."""

    def __init__(self):
        self._lock = threading.Lock()
        self.version = "1.0.0-simple"
        self.samples_seen = 0
        self.high_risk_merchants = {"MERCH-RISKY", "MERCH-B", "MERCH-E"}
        self.high_risk_locations = {"HIGH_RISK"}

    def predict_proba(
        self,
        transaction_id: str,
        account_id: str,
        amount: float,
        merchant_id: str,
        features: Dict[str, Any],
    ) -> Dict[str, Any]:
        """Predict fraud probability using simple rules."""
        prob = 0.0

        # High amount
        if amount > 5000:
            prob += 0.4
        elif amount > 1000:
            prob += 0.2

        # High risk merchant
        if merchant_id in self.high_risk_merchants:
            prob += 0.3

        # High risk location
        if features.get("location") in self.high_risk_locations:
            prob += 0.2

        # Velocity feature
        txn_count = features.get("txn_count_1h", 0)
        if txn_count > 5:
            prob += 0.2

        prob = min(prob, 1.0)

        with self._lock:
            self.samples_seen += 1

        return {"probability": round(prob, 4)}

    def partial_fit(
        self,
        transaction_id: str,
        account_id: str,
        amount: float,
        merchant_id: str,
        is_fraud: bool,
        features: Dict[str, Any],
    ):
        """Record feedback (simple model — stores count only)."""
        with self._lock:
            self.samples_seen += 1


# Singleton instance
online_model = OnlineFraudModel()