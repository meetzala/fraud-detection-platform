# ADR 005 — AWS EKS Infrastructure via Terraform

## Status

Accepted

## Context

The platform needs production-grade infrastructure: managed Kubernetes, managed database, managed Kafka, managed cache, with infrastructure as code for reproducibility.

## Decision

Use AWS EKS (managed Kubernetes), RDS PostgreSQL, MSK (Kafka), ElastiCache (Redis), ALB, all provisioned with Terraform. Environments defined in `terraform/environments/prod/`.

## Alternatives Considered

| Option | Pros | Cons | Why Not |
|--------|------|------|---------|
| EKS + Terraform | Managed K8s, IaC, AWS integration | EKS control plane cost, learning curve | **Chosen** |
| ECS + Terraform | Simpler than EKS, AWS-native | Less flexible, fewer deployment options | EKS gives more control |
| EC2 self-managed K8s | Full control, no EKS fees | High operational burden, patching, upgrades | Too much ops work |
| GCP GKE | Similar to EKS | Multi-cloud complexity, team knows AWS | AWS preferred |

## Consequences

### Positive
- Managed services reduce operational overhead
- Terraform enables reproducible environments
- IRSA for secure service-to-service authentication
- CloudWatch integration for monitoring

### Negative
- EKS control plane ~$73/month
- Terraform state management required (S3 + DynamoDB)
- AWS vendor lock-in

## Mitigation

- Terraform remote state in S3 with DynamoDB locking
- Cost alerts and budgets in AWS
- Documented infrastructure runbook

## Review Date

2027-05-15