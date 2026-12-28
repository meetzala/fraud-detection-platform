# ADR 002 — Stream Processing with Apache Kafka

## Status

Accepted

## Context

The platform needs to ingest transactions at 10k TPS, buffer traffic during spikes, and enable replay for model retraining. Synchronous request-response between services would create cascading failures under load.

## Decision

Use Apache Kafka (managed via AWS MSK) as the event backbone. Topics:
- `fraud.transactions` — Raw incoming transactions
- `fraud.alerts` — Generated fraud alerts

## Alternatives Considered

| Option | Pros | Cons | Why Not |
|--------|------|------|---------|
| Kafka | High throughput, replay, decoupling | Operational complexity (Zookeeper, brokers) | **Chosen** |
| AWS Kinesis | Managed, no ops | Vendor lock-in, higher cost at scale, less ecosystem | Lock-in concerns |
| RabbitMQ | Simple, easy to operate | Lower throughput, no native replay | Not suitable for 10k TPS |
| Direct REST | Simplest | No buffering, cascading failures, no replay | Too fragile |

## Consequences

### Positive
- 10k+ TPS sustained throughput
- Replay capability for model retraining and backtesting
- Decoupled services — can deploy independently
- Buffering during traffic spikes

### Negative
- Additional infrastructure to operate (MSK cluster)
- Eventual consistency — alerts may lag transactions
- Schema management needed for event contracts

## Mitigation

- Confluent Schema Registry or JSON Schema for event validation
- Dead letter queue for malformed events
- Consumer lag monitoring with Prometheus alerts

## Review Date

2027-02-15