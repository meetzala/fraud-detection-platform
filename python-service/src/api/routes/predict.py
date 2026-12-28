"""POST /predict — Fraud probability prediction."""

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Optional, Dict, Any
import time

from src.ml.online_model import online_model

router = APIRouter()


class PredictRequest(BaseModel):
    transaction_id: str
    account_id: str
    amount: float
    merchant_id: str
    transaction_time: Optional[str] = None
    features: Optional[Dict[str, Any]] = None


class PredictResponse(BaseModel):
    transaction_id: str
    fraud_probability: float
    risk_level: str
    model_version: str
    inference_ms: float


@router.post("/predict", response_model=PredictResponse)
async def predict(request: PredictRequest):
    """
    Predict fraud probability for a transaction.

    Uses River HoeffdingTree adaptive random forest for online learning.
    """
    start = time.time()

    try:
        result = online_model.predict_proba(
            transaction_id=request.transaction_id,
            account_id=request.account_id,
            amount=request.amount,
            merchant_id=request.merchant_id,
            features=request.features or {},
        )

        inference_ms = (time.time() - start) * 1000

        prob = result["probability"]
        risk_level = "HIGH" if prob > 0.7 else "MEDIUM" if prob > 0.4 else "LOW"

        return PredictResponse(
            transaction_id=request.transaction_id,
            fraud_probability=prob,
            risk_level=risk_level,
            model_version=online_model.version,
            inference_ms=round(inference_ms, 2),
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))