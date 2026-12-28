# DSA — Algorithm Choices

## 1. Online Fraud Model: Hoeffding Adaptive Tree (River)

**Algorithm:** HoeffdingAdaptiveTreeClassifier — an incremental decision tree for streaming data.

**Why:**
- Designed for online learning — updates with each sample, no retraining needed
- Adapts to concept drift (fraud patterns change over time)
- Low memory footprint — suitable for single-container deployment
- O(log n) prediction time where n = number of leaves

**Tradeoff:** Single-node only; no distributed training. For 10k TPS, we run multiple replicas with independent models.

## 2. Velocity Tracking: Redis Counters with TTL

**Algorithm:** Incrementing counters with time-based expiration (sliding window approximation).

**Why:**
- O(1) increment and read operations
- Sub-millisecond latency — critical for real-time decisions
- Automatic expiry prevents unbounded memory growth
- Atomic operations prevent race conditions under 10k TPS

**Tradeoff:** Approximate sliding window (resets at window boundary), not exact. Acceptable for fraud scoring where precision matters less than speed.

## 3. Duplicate Detection: Hash Set (Database Unique Constraint)

**Algorithm:** Database unique constraint on `transaction_id` + application-level `existsByTransactionId()` check.

**Why:**
- O(1) average lookup with database index
- Guaranteed correctness at the database level
- Prevents double-processing under concurrent consumers

**Tradeoff:** Slight latency for the existence check. Mitigated by connection pooling and read replicas.

## 4. Rule Evaluation: Sequential Threshold Checks

**Algorithm:** Ordered if-else chain with early exit on high-confidence fraud.

**Why:**
- O(k) where k = number of rules (typically < 10)
- Very fast — rules execute before ML model
- Easy to add/remove rules without retraining

**Tradeoff:** Rule order matters — expensive rules should run after cheap ones. First-match semantics may miss combined signals.

## 5. Fraud Scoring: Weighted Risk Aggregation

**Algorithm:** Linear weighted sum of risk signals (amount, velocity, location, ML probability).

**Why:**
- Transparent and explainable — each signal contributes a known weight
- Easy to tune weights based on business feedback
- Combines deterministic rules with probabilistic ML

**Tradeoff:** Linear model may miss non-linear interactions between signals. Mitigated by ML model capturing complex patterns.

## 6. Alert Deduplication: Bloom Filter (Placeholder)

**Algorithm:** Probabilistic data structure for membership testing.

**Why:**
- O(k) insertion and query where k = number of hash functions
- Constant memory regardless of element count
- Very low false positive rate tunable via size

**Tradeoff:** False positives possible (alert suppressed incorrectly). Not yet implemented — planned enhancement.

## Summary Table

| Component | Algorithm | Complexity | Why Chosen |
|-----------|-----------|------------|------------|
| Fraud model | Hoeffding Adaptive Tree | O(log n) predict, O(1) update | Online learning, concept drift |
| Velocity counters | Redis INCR + TTL | O(1) | Sub-millisecond, auto-expiry |
| Duplicate detection | DB unique constraint | O(1) indexed | Correctness under concurrency |
| Rule engine | Sequential if-else | O(k) | Fast, explainable, tunable |
| Risk aggregation | Weighted sum | O(k) | Transparent, combinable |
| Alert dedup | Bloom filter (planned) | O(k) | Constant memory, fast |