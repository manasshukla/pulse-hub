package com.pulsehub.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pulsehub.domain.AlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RedisMessageSubscriber implements MessageListener {
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    private static final String CHANNEL = "pubsub:alerts";
    @Override
    public void onMessage(Message message, byte[] pattern) {
        String messageString = new String(message.getBody());
        log.info("Received message: {}", messageString);
        AlertEvent alert = null;
        try {
            alert = objectMapper.readValue(messageString, AlertEvent.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        log.info("Received alert {} -> Publishing to Redis Backplane", alert.getId());
        messagingTemplate.convertAndSend("/topic/org/" + alert.getOrgId() + "/alerts", alert);

    }
}
