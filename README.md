# fraud-detection-platform

Real-time fraud detection platform at 10k TPS with p99 < 50ms latency.

A polyglot streaming platform built with Java Spring Boot, Python River ML, Kafka, PostgreSQL, Redis, and Terraform on AWS EKS.

## Architecture

```
Transaction → Kafka → Java Enrichment (Spring Boot) → Rules + ML → Alerts → PostgreSQL
                                              ↓
                                        Python ML Service (River online learning)
                                              ↓
                                        PostgreSQL + Redis + Grafana
```

## Tech Stack

- **Java 17 + Spring Boot 3** — Enrichment service, Kafka consumer/producer, rule engine
- **Python + FastAPI + River** — Online ML model (HoeffdingTree/AMF), incremental learning
- **Apache Kafka** — Event streaming (10k TPS)
- **PostgreSQL** — Transaction and alert storage
- **Redis** — Caching and velocity counters
- **Terraform** — AWS infrastructure (EKS, RDS, MSK, ElastiCache, ALB)
- **Kubernetes** — Container orchestration
- **Prometheus + Grafana** — Monitoring and dashboards
- **k6** — Load testing

## Quick Start (Local)

```bash
# Start all services
docker-compose up -d

# Java Service: http://localhost:8080
# Python ML Service: http://localhost:8001
# Prometheus: http://localhost:9090
# Grafana: http://localhost:3000 (admin/admin)
```

## API Endpoints

### Java Enrichment Service (Port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Health check |
| GET | `/metrics` | Prometheus metrics |
| POST | `/enrich` | Enrich a transaction |

### Python ML Service (Port 8001)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Health check |
| GET | `/metrics` | Prometheus metrics |
| POST | `/predict` | Fraud probability prediction |
| POST | `/partial_fit` | Incremental model update |

## Project Structure

```
fraud-detection-platform/
├── java-service/          # Spring Boot enrichment service
├── python-service/        # FastAPI + River online ML
├── terraform/             # AWS infrastructure as code
├── k8s/                   # Kubernetes manifests
├── monitoring/            # Prometheus + Grafana config
├── k6/                    # Load test scripts
├── docs/                  # Architecture, ADRs, DSA analysis
└── .github/workflows/     # CI/CD pipelines
```

## Definition of Done

- [ ] Live demo accessible via HTTPS
- [ ] Architecture diagram in README (Mermaid)
- [ ] System design doc (docs/architecture/system-design.md)
- [ ] 6 ADRs in docs/decisions/adr/
- [ ] DSA analysis (docs/dsa/algorithm-choices.md)
- [ ] Limitations section in README
- [ ] Load test report (docs/load-test-report.html)
- [ ] Monitoring dashboard screenshot + link
- [ ] CI/CD deploys (GitHub Actions → cloud)
- [ ] Blog post published

## License

MIT License