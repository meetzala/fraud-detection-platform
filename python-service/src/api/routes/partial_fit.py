"""POST /partial_fit — Incremental model update."""

from fastapi import APIRouter, HTTPException
from pydantic import BaseModel
from typing import Dict, Any, Optional

from src.ml.online_model import online_model

router = APIRouter()


class PartialFitRequest(BaseModel):
    transaction_id: str
    account_id: str
    amount: float
    merchant_id: str
    is_fraud: bool  # Ground truth label
    features: Optional[Dict[str, Any]] = None


class PartialFitResponse(BaseModel):
    status: str
    model_version: str
    samples_seen: int


@router.post("/partial_fit", response_model=PartialFitResponse)
async def partial_fit(request: PartialFitRequest):
    """
    Incrementally update the online learning model with ground truth.

    Called when a transaction is confirmed as fraud or legitimate.
    """
    try:
        online_model.partial_fit(
            transaction_id=request.transaction_id,
            account_id=request.account_id,
            amount=request.amount,
            merchant_id=request.merchant_id,
            is_fraud=request.is_fraud,
            features=request.features or {},
        )

        return PartialFitResponse(
            status="updated",
            model_version=online_model.version,
            samples_seen=online_model.samples_seen,
        )
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))