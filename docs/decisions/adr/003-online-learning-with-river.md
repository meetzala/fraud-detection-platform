# ADR 003 — Online Learning with River

## Status

Accepted

## Context

Fraud patterns evolve daily. A batch-trained model becomes stale quickly. We need incremental learning that updates with every confirmed fraud/legitimate label.

## Decision

Use River's `HoeffdingAdaptiveTreeClassifier` for online fraud prediction. Model updates via `partial_fit` endpoint whenever ground truth is confirmed.

## Alternatives Considered

| Option | Pros | Cons | Why Not |
|--------|------|------|---------|
| River | Built for online learning, lightweight, active development | Single-node (no distributed training), Python-only | **Chosen** |
| scikit-learn + retrain | Familiar, rich ecosystem | Batch-only, retraining is expensive and slow | Not suitable for real-time |
| XGBoost | High accuracy, industry standard | No native online learning, retraining required | Not online-capable |
| Vowpal Wabbit | Fast online learning | Steeper learning curve, less Pythonic | Team familiarity with River |

## Consequences

### Positive
- Model adapts to new fraud patterns within minutes
- No retraining jobs needed — learn on every feedback
- Small memory footprint
- Simple `partial_fit` API

### Negative
- Model state in memory — restart loses progress (mitigated by periodic checkpointing)
- Single Python process limits throughput
- No built-in drift detection (added custom metric)

## Mitigation

- Periodic model checkpoint to disk/S3
- Rolling AUC metric to detect drift
- Canary deployment for model updates

## Review Date

2027-03-15