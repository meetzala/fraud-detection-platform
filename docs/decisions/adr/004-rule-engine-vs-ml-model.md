# ADR 004 — Rule Engine + ML Model (Hybrid Detection)

## Status

Accepted

## Context

Fraud detection benefits from both deterministic rules (known bad patterns) and probabilistic ML (unknown patterns). Using only one approach misses either obvious fraud or subtle patterns.

## Decision

Use a hybrid approach: Java RuleEngine runs first (velocity, amount, location rules), then Python ML model assigns fraud probability. Final decision combines both signals.

## Alternatives Considered

| Option | Pros | Cons | Why Not |
|--------|------|------|---------|
| Rules only | Deterministic, explainable, fast | Misses new patterns, hard to maintain at scale | Too rigid |
| ML only | Covers subtle patterns, adapts | Black box, false positives, needs training data | Not explainable enough |
| Hybrid (rules + ML) | Best of both: rules catch obvious fraud, ML catches subtle | More complex, two systems to tune | **Chosen** |

## Consequences

### Positive
- Rules catch known fraud patterns instantly (zero ML latency)
- ML catches novel patterns rules miss
- Explainable: rule violations are logged with reasons
- Tiered: cheap rules first, expensive ML only when needed

### Negative
- More components to maintain
- Threshold tuning required for both systems
- Potential conflicting signals (rule says fraud, ML says legitimate)

## Mitigation

- Configurable rule thresholds via ConfigMap
- ML probability as tiebreaker when rules are ambiguous
- Audit log of all decisions with reasons

## Review Date

2027-04-15