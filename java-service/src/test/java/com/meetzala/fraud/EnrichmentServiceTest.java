package com.meetzala.fraud;

import com.meetzala.fraud.model.Transaction;
import com.meetzala.fraud.repository.TransactionRepository;
import com.meetzala.fraud.repository.AlertRepository;
import com.meetzala.fraud.service.EnrichmentService;
import com.meetzala.fraud.service.RuleEngine;
import com.meetzala.fraud.service.VelocityService;
import com.meetzala.fraud.producer.AlertProducer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EnrichmentServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AlertRepository alertRepository;

    @Mock
    private RuleEngine ruleEngine;

    @Mock
    private VelocityService velocityService;

    @Mock
    private AlertProducer alertProducer;

    @InjectMocks
    private EnrichmentService enrichmentService;

    @Test
    void testProcessNewTransaction() {
        Transaction tx = new Transaction();
        tx.setTransactionId("TXN-001");
        tx.setAccountId("ACC-001");
        tx.setAmount(new BigDecimal("100.00"));
        tx.setTransactionTime(Instant.now());

        when(transactionRepository.existsByTransactionId("TXN-001")).thenReturn(false);
        when(transactionRepository.save(tx)).thenReturn(tx);
        when(velocityService.checkVelocity("ACC-001", new BigDecimal("100.00"))).thenReturn(0.1);
        when(ruleEngine.evaluate(any(), any())).thenReturn(new RuleEngine.FraudAssessment(false, 0.1, null, null, null));

        enrichmentService.process(tx);

        verify(transactionRepository, times(1)).save(tx);
        verify(alertProducer, never()).sendAlert(any());
    }

    @Test
    void testProcessDuplicateTransaction() {
        Transaction tx = new Transaction();
        tx.setTransactionId("TXN-DUP");

        when(transactionRepository.existsByTransactionId("TXN-DUP")).thenReturn(true);

        enrichmentService.process(tx);

        verify(transactionRepository, never()).save(any());
    }
}