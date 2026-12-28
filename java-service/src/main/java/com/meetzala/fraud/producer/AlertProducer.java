package com.meetzala.fraud.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meetzala.fraud.model.Alert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlertProducer {

    private static final Logger log = LoggerFactory.getLogger(AlertProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${kafka.topic.alerts:fraud.alerts}")
    private String alertsTopic;

    public AlertProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void sendAlert(Alert alert) {
        try {
            String json = objectMapper.writeValueAsString(alert);
            kafkaTemplate.send(alertsTopic, alert.getAlertId(), json);
            log.info("Sent alert {} to topic {}", alert.getAlertId(), alertsTopic);
        } catch (Exception e) {
            log.error("Failed to send alert: {}", alert.getAlertId(), e);
        }
    }
}