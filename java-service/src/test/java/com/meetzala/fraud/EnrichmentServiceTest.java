package com.meetzala.fraud;

import com.meetzala.fraud.model.Transaction;
import com.meetzala.fraud.repository.TransactionRepository;
import com.meetzala.fraud.service.EnrichmentService;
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
    private EnrichmentService enrichmentService;

    @InjectMocks
    private EnrichmentService service;

    @Test
    void testProcessNewTransaction() {
        Transaction tx = new Transaction();
        tx.setTransactionId("TXN-001");
        tx.setAccountId("ACC-001");
        tx.setAmount(new BigDecimal("100.00"));
        tx.setTransactionTime(Instant.now());

        when(transactionRepository.existsByTransactionId("TXN-001")).thenReturn(false);
        when(transactionRepository.save(tx)).thenReturn(tx);

        service.process(tx);

        verify(transactionRepository, times(1)).save(tx);
    }

    @Test
    void testProcessDuplicateTransaction() {
        Transaction tx = new Transaction();
        tx.setTransactionId("TXN-DUP");

        when(transactionRepository.existsByTransactionId("TXN-DUP")).thenReturn(true);

        service.process(tx);

        verify(transactionRepository, never()).save(any());
    }
}