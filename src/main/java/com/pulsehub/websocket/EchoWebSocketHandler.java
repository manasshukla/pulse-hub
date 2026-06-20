package com.pulsehub.websocket;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

public class EchoWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(EchoWebSocketHandler.class);

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("=== HANDSHAKE SUCCESSFUL ===");
        log.info("Session ID: {}", session.getId());
        log.info("Handshake Headers: {}", session.getHandshakeHeaders());
        log.info("URI: {}", session.getUri());
        log.info("=============================");
        
        session.sendMessage(new TextMessage("SYSTEM: You are connected to the raw WebSocket endpoint!"));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        log.info("Received message from session {}: {}", session.getId(), payload);
        
        // Echo the message back
        session.sendMessage(new TextMessage("ECHO: " + payload));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("=== CONNECTION CLOSED ===");
        log.info("Session ID: {}", session.getId());
        log.info("Reason: {}", status);
        log.info("=========================");
    }
}
