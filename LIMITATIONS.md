# Limitations

This document describes the known limitations of the fraud-detection-platform.

## 1. Latency Under Load

**Limitation:** At peak load (10k TPS), end-to-end latency may exceed the p99 < 50ms target during cold starts or GC pauses.

**Impact:** Some transactions may experience delayed fraud decisions.

**Forward-looking:** Tune JVM GC settings, increase Kafka partition count, add auto-scaling based on lag metrics.

## 2. Model Drift

**Limitation:** The River online learning model (HoeffdingTree) adapts incrementally but may drift as fraud patterns evolve.

**Impact:** False positives/negatives may increase over time without retraining.

**Forward-looking:** Implement daily retraining batch jobs, monitor drift with Evidently AI, A/B test model versions.

## 3. Single Region Deployment

**Limitation:** The reference Terraform deployment targets a single AWS region (us-east-1).

**Impact:** No cross-region failover; regional outage affects the entire platform.

**Forward-looking:** Multi-region active-active deployment with Route 53 health checks.

## 4. OAuth/Authentication

**Limitation:** The API endpoints do not include authentication/authorization in the reference implementation.

**Impact:** Anyone with network access can submit transactions or queries.

**Forward-looking:** Add JWT-based auth, API gateway (Kong or AWS API Gateway), rate limiting per API key.

## 5. Data Retention

**Limitation:** PostgreSQL and Kafka topics have no automated retention policies in the reference setup.

**Impact:** Storage grows unbounded; older fraud history may be lost or costly.

**Forward-looking:** Configure Kafka retention (7-30 days), PostgreSQL partitioning by date, archive to S3 Glacier.

## 6. Rule Engine Simplicity

**Limitation:** The custom rule engine supports velocity checks and merchant lookups but not complex rule chaining.

**Impact:** Sophisticated fraud patterns (e.g., coordinated synthetic identity) may not be detected.

**Forward-looking:** Integrate Drools or a rules DSL, support rule versioning and hot-reload.

## 7. Testing Scope

**Limitation:** Unit tests cover core logic; integration tests with Testcontainers are included but end-to-end tests are limited.

**Impact:** Production bugs in service interactions may only surface in staging.

**Forward-looking:** Add contract testing (Pact), chaos engineering, canary deployments.