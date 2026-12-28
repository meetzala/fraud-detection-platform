# ADR 006 — Security and Compliance

## Status

Accepted

## Context

The platform handles financial transaction data. Security is critical: encryption, access control, secrets management, and audit logging.

## Decision

- IAM Roles for Service Accounts (IRSA) on EKS
- AWS Secrets Manager for database credentials and API keys
- Secrets Manager CSI driver to mount secrets as files
- Network policies to restrict inter-service communication
- ALB with AWS WAF for common attack patterns
- TLS via ACM certificates
- Audit logging of all fraud decisions

## Alternatives Considered

| Option | Pros | Cons | Why Not |
|--------|------|------|---------|
| IRSA + Secrets Manager | Fine-grained IAM, automatic rotation, no secrets in code | Additional setup complexity | **Chosen** |
| Kubernetes secrets | Simple, native | Base64-encoded (not encrypted), etcd storage risk | Not secure enough |
| HashiCorp Vault | Advanced features, multi-cloud | Additional infrastructure to operate | Overkill for current scale |
| Environment variables | Simplest | Secrets in process list, pod specs, logs | Security anti-pattern |

## Consequences

### Positive
- Fine-grained access control per service
- Automatic secret rotation support
- No secrets in source code or container images
- Audit trail for compliance

### Negative
- Additional AWS services to configure
- Secrets Manager costs
- CSI driver adds complexity to EKS setup

## Mitigation

- Least-privilege IAM policies
- Regular access reviews
- Documented incident response procedure

## Review Date

2027-06-15