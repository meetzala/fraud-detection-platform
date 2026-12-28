# ADR 001 — Polyglot Architecture: Java + Python

## Status

Accepted

## Context

The fraud detection platform needs to handle two distinct concerns:
1. **Stream enrichment**: Kafka consumption, rule evaluation, PostgreSQL persistence, Redis caching
2. **Online ML**: Incremental model updates, fraud probability prediction

A single-language stack would force compromises on either stream processing maturity or ML library quality.

## Decision

Use Java Spring Boot 3 for the enrichment service and Python FastAPI + River for the ML service. Services communicate via REST (`/predict`, `/partial_fit`) and Kafka.

## Alternatives Considered

| Option | Pros | Cons | Why Not |
|--------|------|------|---------|
| All-Java | Single language, simpler ops | DL4J/TSF is immature compared to River/scikit-learn | ML quality would suffer |
| All-Python | Great ML ecosystem | Spring Cloud Stream/Kafka support weaker than Spring Boot | Stream processing less robust |
| Go + Python | Fast, good concurrency | Less mature Kafka consumer, smaller ML ecosystem | Team familiarity with Java |
| Java + Python | Best of both: Spring Boot stream processing + River online ML | Two languages to maintain, service boundary complexity | **Chosen** |

## Consequences

### Positive
- Java handles 10k TPS stream processing with mature Kafka client
- River provides state-of-the-art online learning algorithms
- Each service can be scaled independently
- Clear separation of concerns

### Negative
- Two language runtimes to manage
- Serialization boundary (JSON over REST)
- Need to maintain two Docker images, two CI pipelines

## Mitigation

- Shared Kafka topics as the integration contract
- JSON schema versioning for event contracts
- Docker Compose for local development of both services

## Review Date

2027-01-15