"""GET /metrics — Application metrics."""

from fastapi import APIRouter

router = APIRouter()


@router.get("/metrics")
async def metrics():
    return {
        "service": "fraud-ml-service",
        "version": "1.0.0",
        "model": "HoeffdingTree (River)",
        "endpoints": ["/predict", "/partial_fit", "/health", "/metrics"],
    }