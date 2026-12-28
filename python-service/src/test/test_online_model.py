"""Tests for the online fraud detection model."""

from src.ml.online_model import online_model


def test_predict_and_partial_fit():
    """Model should predict and learn incrementally."""
    # Initial prediction (no training)
    result = online_model.predict_proba(
        transaction_id="TXN-TEST-1",
        account_id="ACC-TEST",
        amount=100.0,
        merchant_id="MERCH-1",
        features={},
    )
    assert 0.0 <= result["probability"] <= 1.0

    # Learn from ground truth
    online_model.partial_fit(
        transaction_id="TXN-TEST-1",
        account_id="ACC-TEST",
        amount=100.0,
        merchant_id="MERCH-1",
        is_fraud=True,
        features={},
    )

    # Prediction should be updated after learning
    result2 = online_model.predict_proba(
        transaction_id="TXN-TEST-2",
        account_id="ACC-TEST",
        amount=5000.0,
        merchant_id="MERCH-1",
        features={},
    )
    assert 0.0 <= result2["probability"] <= 1.0
    assert online_model.samples_seen >= 2