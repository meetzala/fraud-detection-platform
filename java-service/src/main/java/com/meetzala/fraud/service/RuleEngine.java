package com.meetzala.fraud.service;

import com.meetzala.fraud.model.Alert;
import com.meetzala.fraud.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class RuleEngine {

    private static final Logger log = LoggerFactory.getLogger(RuleEngine.class);

    private static final BigDecimal HIGH_AMOUNT_THRESHOLD = new BigDecimal("5000.00");
    private static final double HIGH_FRAUD_SCORE_THRESHOLD = 0.7;

    private final VelocityService velocityService;

    public RuleEngine(VelocityService velocityService) {
        this.velocityService = velocityService;
    }

    /**
     * Evaluate transaction against rules and return fraud assessment.
     * Returns null if no fraud detected, otherwise returns alert details.
     */
    public FraudAssessment evaluate(Transaction transaction, Double velocityScore) {
        double riskScore = 0.0;
        StringBuilder reasons = new StringBuilder();

        // Rule 1: High amount
        if (transaction.getAmount() != null && transaction.getAmount().compareTo(HIGH_AMOUNT_THRESHOLD) > 0) {
            riskScore += 0.3;
            reasons.append("High amount (").append(transaction.getAmount()).append("); ");
        }

        // Rule 2: High velocity
        if (velocityScore != null && velocityScore > 0.5) {
            riskScore += 0.4;
            reasons.append("High velocity score (").append(velocityScore).append("); ");
        }

        // Rule 3: High-risk location
        if (transaction.getLocation() != null && transaction.getLocation().contains("HIGH_RISK")) {
            riskScore += 0.3;
            reasons.append("High-risk location; ");
        }

        double score = Math.min(riskScore, 1.0);
        transaction.setFraudScore(score);

        if (score >= HIGH_FRAUD_SCORE_THRESHOLD) {
            transaction.setStatus(Transaction.TransactionStatus.FLAGGED);
            return new FraudAssessment(true, score, "RULE_VIOLATION", "HIGH",
                "Rule-based fraud detection: " + reasons.toString());
        } else {
            transaction.setStatus(Transaction.TransactionStatus.APPROVED);
            return new FraudAssessment(false, score, null, null, null);
        }
    }

    public record FraudAssessment(
        boolean isFraud,
        double fraudScore,
        String alertType,
        String severity,
        String description
    ) {}
}