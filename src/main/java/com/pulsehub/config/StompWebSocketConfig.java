package com.pulsehub.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker
public class StompWebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        // Enable a simple in-memory message broker to carry messages back to clients on destinations prefixed with /topic
        config.enableSimpleBroker("/topic");

        // Designate the /app prefix for messages that are bound for methods annotated with @MessageMapping
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void configureWebSocketTransport(org.springframework.web.socket.config.annotation.WebSocketTransportRegistration registry) {
        registry.setSendTimeLimit(10 * 1000) // 10 seconds max to send a message
                .setSendBufferSizeLimit(512 * 1024) // 512KB max buffer per session
                .setMessageSizeLimit(128 * 1024); // 128KB max message size
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // Register the STOMP endpoint at /ws-stomp for raw WebSocket connections
        registry.addEndpoint("/ws-stomp")
                .setAllowedOriginPatterns("*");

        // Register the STOMP endpoint with SockJS fallback support
        registry.addEndpoint("/ws-stomp-sockjs")
                .setAllowedOriginPatterns("*")
                .withSockJS();
    }
}
