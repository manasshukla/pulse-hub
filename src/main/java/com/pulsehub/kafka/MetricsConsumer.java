package com.pulsehub.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsConsumer {

    private final SimpMessagingTemplate template;

    @KafkaListener(topics = "system-metrics", groupId = "pulse-hub-consumers")
    public void consume(String message) {
        String destination = "/topic/metrics";

        log.info("Kafka -> WebSocket Bridge: Routing message {} to {}", message, destination);
        
        // Broadcast the JSON string directly to the WebSocket topic
        template.convertAndSend(destination, message);
    }
}
