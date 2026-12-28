package com.meetzala.fraud.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetzala.fraud.model.Transaction;
import com.meetzala.fraud.service.EnrichmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

@Service
public class TransactionConsumer {

    private static final Logger log = LoggerFactory.getLogger(TransactionConsumer.class);

    private final EnrichmentService enrichmentService;
    private final ObjectMapper objectMapper;

    public TransactionConsumer(EnrichmentService enrichmentService, ObjectMapper objectMapper) {
        this.enrichmentService = enrichmentService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
        topics = "${kafka.topic.transactions:fraud.transactions}",
        groupId = "fraud-enrichment-group"
    )
    public void consume(@Payload String message,
                        @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                        @Header(KafkaHeaders.OFFSET) Long offset) {
        try {
            log.info("Received transaction from topic {} offset {}", topic, offset);

            Transaction transaction = objectMapper.readValue(message, Transaction.class);

            enrichmentService.process(transaction);

            log.info("Processed transaction: {}", transaction.getTransactionId());
        } catch (Exception e) {
            log.error("Error processing transaction from offset {}", offset, e);
        }
    }
}