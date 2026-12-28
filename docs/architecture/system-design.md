# fraud-detection-platform — System Design

## Overview

Real-time fraud detection platform processing 10k TPS with p99 < 50ms latency. Polyglot architecture: Java Spring Boot enrichment service, Python River online ML, Kafka streaming, PostgreSQL/Redis storage, deployed on AWS EKS via Terraform.

## C4 Context Diagram

```mermaid
graph TD
    User((User / App)) -->|Submit transaction| API[API Gateway / ALB]
    API -->|HTTP| JavaSvc[Java Enrichment Service]
    JavaSvc -->|Produce| Kafka[(Apache Kafka)]
    Kafka -->|Consume| JavaSvc
    JavaSvc -->|gRPC / HTTP| PythonSvc[Python ML Service]
    PythonSvc -->|Predict| Model[(River Online Model)]
    JavaSvc -->|Store| Postgres[(PostgreSQL)]
    JavaSvc -->|Cache| Redis[(Redis)]
    JavaSvc -->|Produce alerts| Kafka
    Kafka -->|Consume| AlertConsumer[Alert Consumer]
    AlertConsumer -->|Store| Postgres
    Prometheus[Prometheus] -->|Scrape| JavaSvc
    Prometheus -->|Scrape| PythonSvc
    Grafana[Grafana] -->|Visualize| Prometheus
    Cron[GitHub Actions Cron] -->|Daily retrain| Retrain[Retrain Pipeline]
```

## C4 Container Diagram

```mermaid
graph TD
    subgraph Client Layer
        Client[Web / Mobile App]
    end

    subgraph Edge
        ALB[AWS ALB]
    end

    subgraph Kubernetes Cluster ["AWS EKS Cluster"]
        ns[Namespace: default]

        subgraph Java Service Deployment
            JavaPod[Pod: java-enrichment-service x3]
            JavaContainer[Container: Spring Boot 3]
        end

        subgraph Python Service Deployment
            PythonPod[Pod: python-ml-service x2]
            PythonContainer[Container: FastAPI + River]
        end
    end

    subgraph Data Plane
        Kafka[(Apache Kafka / MSK)]
        Postgres[(Amazon RDS PostgreSQL)]
        Redis[(Amazon ElastiCache Redis)]
    end

    subgraph Observability
        Prometheus[Prometheus]
        Grafana[Grafana Cloud]
    end

    Client -->|HTTPS| ALB
    ALB -->|HTTP| JavaContainer
    JavaContainer -->|Produce/Consume| Kafka
    JavaContainer -->|REST| PythonContainer
    JavaContainer -->|JDBC| Postgres
    JavaContainer -->|Redis protocol| Redis
    PythonContainer -->|Inference| Model[(HoeffdingTree Model)]
    JavaContainer -->|Metrics| Prometheus
    PythonContainer -->|Metrics| Prometheus
    Prometheus -->|Dashboards| Grafana
```

## Component Diagram — Java Enrichment Service

```mermaid
flowchart TD
    In[Kafka Consumer<br/>TransactionConsumer] --> Enrich[EnrichmentService]
    Enrich --> Velocity[VelocityService<br/>Redis counters]
    Enrich --> Rules[RuleEngine<br/>Amount, location, velocity]
    Rules --> Alert[AlertProducer<br/>Kafka alerts topic]
    Enrich --> Save[TransactionRepository<br/>PostgreSQL JPA]
    Save --> DB[(PostgreSQL)]
    Alert --> KafkaOut[(Kafka: fraud.alerts)]
```

## Component Diagram — Python ML Service

```mermaid
flowchart TD
    Predict[POST /predict] --> Model[River HoeffdingAdaptiveTree]
    Predict --> FeatureStore[Feature Store<br/>Velocity features]
    Fit[POST /partial_fit] --> Model
    Model --> Metrics[Rolling AUC metric]
    Model --> State[Model state in memory]
```

## Tradeoffs

| Decision | Rationale | Alternative Considered |
|----------|-----------|----------------------|
| Java Spring Boot for enrichment | Mature Kafka support, strong typing, Actuator metrics | Go (faster startup, less ecosystem), Node.js (single-threaded) |
| Python + River for ML | Purpose-built online learning, incremental `partial_fit` | scikit-learn (batch only), XGBoost (no native online learning) |
| Apache Kafka | 10k TPS, replay capability, decoupling | AWS Kinesis (vendor lock-in), RabbitMQ (lower throughput) |
| PostgreSQL | ACID transactions, JSONB support, familiar | MongoDB (less consistency), Cassandra (operational complexity) |
| Redis | Sub-millisecond velocity counters | In-memory maps (no persistence), DynamoDB (higher latency) |
| AWS EKS + Terraform | IaC, container orchestration, zero-downtime deploys | ECS (simpler, less flexible), EC2 (more management overhead) |

## Data Flow

1. **Client submits transaction** via HTTPS to ALB → Java enrichment service
2. **Java consumer** reads raw transactions from Kafka topic `fraud.transactions`
3. **EnrichmentService** saves transaction to PostgreSQL, checks velocity via Redis
4. **RuleEngine** evaluates amount, location, velocity rules → sets fraud score
5. **Python ML service** predicts fraud probability via `/predict` endpoint
6. **Alert generated** if risk score > 0.7 → published to Kafka `fraud.alerts`
7. **AlertConsumer** stores alert in PostgreSQL
8. **Feedback loop**: confirmed fraud/legitimate → `/partial_fit` updates River model
9. **Prometheus** scrapes both services → **Grafana** dashboards

## Scalability

- Java service: 3 replicas, horizontal pod autoscaling on CPU > 70%
- Python service: 2 replicas, horizontal pod autoscaling on request latency
- Kafka: 3 broker nodes, 12 partitions for `fraud.transactions`
- PostgreSQL: db.r6g.large with read replicas for analytics queries
- Redis: ElastiCache with automatic failover

## Security

- IAM roles for service accounts (IRSA) on EKS
- Secrets stored in AWS Secrets Manager, mounted via CSI driver
- Network policies restrict inter-service communication
- ALB with WAF rules for common attack patterns
- TLS encryption in transit (ACM certificates)