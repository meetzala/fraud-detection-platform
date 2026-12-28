# Changelog

## [1.0.0] — Week 5-8: Capstone Release

### Added
- Java Spring Boot 3 enrichment service with Kafka consumer/producer
- Python FastAPI + River online ML service (HoeffdingAdaptiveTree)
- Kafka topics: fraud.transactions, fraud.alerts
- PostgreSQL schema: transactions, alerts tables
- Redis velocity counters
- Rule engine: amount, velocity, location checks
- REST APIs: /enrich, /predict, /partial_fit, /health, /metrics
- Dockerfiles for both services
- docker-compose.yml for local development
- Kubernetes deployment and service manifests
- Terraform infrastructure for AWS (EKS, RDS, MSK, ElastiCache, ALB)
- Prometheus + Grafana monitoring configuration
- k6 load test script (10k TPS target)
- 6 ADRs documenting architectural decisions
- DSA analysis document
- Limitations document
- GitHub Actions CI/CD pipelines
- C4 architecture diagrams

### Changed
- N/A (initial capstone release)

## [0.1.0] — Week 1-4 Foundation

### Added
- See email-ai and machine-learning-projects repos