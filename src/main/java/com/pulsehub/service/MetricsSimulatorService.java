package com.pulsehub.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulsehub.domain.MetricsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Random;
import java.util.UUID;

@Slf4j
@Service
//@EnableScheduling
@RequiredArgsConstructor
public class MetricsSimulatorService {

    private static final String TOPIC = "system-metrics";
    private final KafkaTemplate<String, String> kafkaTemplate;
    private static final Random rand = new Random();
    private final ObjectMapper objectMapper;

//    @Scheduled(fixedRate = 2000)
    public void pushMetricsToKafka() {
        String jsonPayload = generateRandomMetricsEvent();
        if (jsonPayload != null) {
            kafkaTemplate.send(TOPIC, jsonPayload);
        }
    }

    private String generateRandomMetricsEvent() {
        try {
            var event = new MetricsEvent(
                    UUID.randomUUID().toString(),
                    rand.nextDouble(30, 90),
                    rand.nextDouble(10, 90),
                    Instant.now().toString());

            // This is where Jackson serializes the Java Record to a JSON String!
            String jsonString = objectMapper.writeValueAsString(event);

            log.info("Sending event to Kafka : {}", jsonString);

            return jsonString;
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize MetricsEvent to JSON", e);
            return null;
        }
    }
}
