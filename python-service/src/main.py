"""FastAPI application entry point for fraud detection ML service."""

from fastapi import FastAPI
from prometheus_client import Counter, Histogram, generate_latest, CONTENT_TYPE_LATEST
from starlette.responses import Response

from src.api.routes import predict, partial_fit, health, metrics as metrics_route

# --- Prometheus metrics ---
REQUEST_COUNT = Counter(
    "ml_service_requests_total",
    "Total number of ML service API requests",
    ["method", "endpoint", "status"],
)
REQUEST_LATENCY = Histogram(
    "ml_service_request_duration_seconds",
    "ML service request latency in seconds",
    ["method", "endpoint"],
)

# --- App ---
app = FastAPI(
    title="Fraud ML Service",
    description="Online fraud detection using River incremental learning",
    version="1.0.0",
)

app.include_router(predict.router, prefix="")
app.include_router(partial_fit.router, prefix="")
app.include_router(health.router, prefix="")
app.include_router(metrics_route.router, prefix="")


@app.get("/health")
async def health():
    """Health check endpoint."""
    return {"status": "healthy", "service": "fraud-ml-service"}


@app.get("/metrics")
async def prometheus_metrics():
    """Prometheus metrics endpoint."""
    return Response(
        content=generate_latest(),
        media_type=CONTENT_TYPE_LATEST,
    )


@app.middleware("http")
async def metrics_middleware(request, call_next):
    """Track request count and latency."""
    import time

    start = time.time()
    response = await call_next(request)
    duration = time.time() - start

    REQUEST_COUNT.labels(
        method=request.method,
        endpoint=request.url.path,
        status=response.status_code,
    ).inc()
    REQUEST_LATENCY.labels(
        method=request.method,
        endpoint=request.url.path,
    ).observe(duration)

    return response