package com.meetzala.fraud.service;

import com.meetzala.fraud.model.Alert;
import com.meetzala.fraud.model.Transaction;
import com.meetzala.fraud.producer.AlertProducer;
import com.meetzala.fraud.repository.AlertRepository;
import com.meetzala.fraud.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class EnrichmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrichmentService.class);

    private final TransactionRepository transactionRepository;
    private final AlertRepository alertRepository;
    private final RuleEngine ruleEngine;
    private final VelocityService velocityService;
    private final AlertProducer alertProducer;

    public EnrichmentService(TransactionRepository transactionRepository,
                             AlertRepository alertRepository,
                             RuleEngine ruleEngine,
                             VelocityService velocityService,
                             AlertProducer alertProducer) {
        this.transactionRepository = transactionRepository;
        this.alertRepository = alertRepository;
        this.ruleEngine = ruleEngine;
        this.velocityService = velocityService;
        this.alertProducer = alertProducer;
    }

    @Transactional
    public void process(Transaction transaction) {
        if (transactionRepository.existsByTransactionId(transaction.getTransactionId())) {
            log.warn("Duplicate transaction: {}", transaction.getTransactionId());
            return;
        }

        if (transaction.getCurrency() == null) {
            transaction.setCurrency("USD");
        }
        if (transaction.getTransactionTime() == null) {
            transaction.setTransactionTime(Instant.now());
        }

        transaction = transactionRepository.save(transaction);

        Double velocityScore = velocityService.checkVelocity(
            transaction.getAccountId(),
            transaction.getAmount()
        );

        RuleEngine.FraudAssessment assessment = ruleEngine.evaluate(transaction, velocityScore);

        if (assessment.isFraud()) {
            generateAlert(transaction, assessment.alertType(), assessment.severity(),
                assessment.description(), assessment.fraudScore());
        }

        log.info("Enriched transaction {} with status {}", transaction.getTransactionId(), transaction.getStatus());
    }

    public void generateAlert(Transaction transaction, String alertType, String severity, String description, Double fraudScore) {
        Alert alert = new Alert();
        alert.setAlertId("ALERT-" + UUID.randomUUID().toString().substring(0, 8));
        alert.setTransactionId(transaction.getTransactionId());
        alert.setAccountId(transaction.getAccountId());
        alert.setAlertType(alertType);
        alert.setSeverity(severity);
        alert.setDescription(description);
        alert.setFraudScore(fraudScore);

        alertRepository.save(alert);
        alertProducer.sendAlert(alert);

        transaction.setStatus(Transaction.TransactionStatus.FLAGGED);
        transactionRepository.save(transaction);
    }
}