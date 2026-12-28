# Designing a Real-Time Fraud System at 10k TPS

*How I built a polyglot fraud detection platform with Java Spring Boot, Python River ML, Kafka, and AWS EKS.*

## The Problem

Credit card fraud costs businesses billions annually. Traditional batch ML systems detect fraud hours or days too late. I needed a **real-time** system: transaction comes in, decision goes out in under 50ms (p99), at 10,000 transactions per second.

## Architecture Overview

The system is polyglot by design:

1. **Java Spring Boot** — Enrichment service: consumes raw transactions from Kafka, applies velocity rules, enriches with merchant data, produces enriched events.
2. **Python FastAPI + River** — Online ML service: incremental fraud probability using HoeffdingTree Adaptive Random Forest, updates with every feedback loop.
3. **Apache Kafka** — The backbone: buffers traffic, decouples services, enables replay.
4. **PostgreSQL + Redis** — Transaction storage, alert persistence, velocity counters.
5. **Terraform + AWS EKS** — Infrastructure as code, container orchestration.

## Data Flow

```
Transaction API → Kafka (transactions topic)
                    ↓
            Java Enrichment Service
            (Spring Boot + Kafka Consumer)
                    ↓
            Rule Engine (velocity, merchant, amount)
                    ↓
            Python ML Service (Fraud probability)
                    ↓
            Kafka (alerts topic) → PostgreSQL + Dashboard
```

## Key Technical Decisions

### Why Java for Enrichment?

Spring Boot's Kafka support is mature. The enrichment service needs low-latency stream processing, JPA for PostgreSQL, and Actuator for metrics. Java's strong typing helps when schema evolves.

### Why Python + River for ML?

River is purpose-built for online learning. Unlike scikit-learn (batch), River updates the model incrementally with `partial_fit` — perfect for fraud where patterns change daily.

### Why Kafka?

Kafka handles 10k TPS easily, provides replay capability (reprocess yesterday's fraud with today's model), and decouples producers from consumers.

## Metrics That Matter

- **p99 latency < 50ms** — End-to-end decision time
- **10k TPS sustained** — Throughput under load
- **False positive rate** — Legitimate transactions blocked
- **Fraud detection rate** — Actual fraud caught
- **Model drift** — How fast accuracy degrades

## Lessons Learned

1. **Online learning needs guardrails.** A HoeffdingTree can overfit on recent data. We added a drift detector and rollback to previous model versions.
2. **Kafka consumer lag is your canary.** If lag grows, your Java consumer can't keep up — scale it before latency spikes.
3. **Separate concerns.** Java handles rules and routing; Python handles probability. Mixing them slows both down.
4. **Observability from day one.** Prometheus + Grafana caught a memory leak in the Python service before it hit production.

## What's Next

- Multi-region active-active deployment
- Rule engine with Drools + hot reload
- Graph-based fraud ring detection (Neo4j)
- Explainable AI (SHAP values per transaction)

The code is open source: [github.com/meetzala/fraud-detection-platform](https://github.com/meetzala/fraud-detection-platform)

---

*Meet Zala — ML Engineer | MLOps | Platform*