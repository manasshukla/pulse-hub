package com.pulsehub.websocket;

import com.pulsehub.domain.AlertEvent;
import com.pulsehub.service.AlertService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;

import java.lang.reflect.Type;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AlertWebSocketIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private AlertService alertService;

    private WebSocketStompClient stompClient;

    @BeforeEach
    public void setup() {
        stompClient = new WebSocketStompClient(new StandardWebSocketClient());
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());
    }

    @Test
    public void testWebSocketAlertSubscriptionAndClaim() throws Exception {
        String wsUrl = "ws://localhost:" + port + "/ws-stomp";
        
        BlockingQueue<AlertEvent> receivedAlerts = new LinkedBlockingDeque<>();
        
        // 1. Connect to the STOMP endpoint
        CompletableFuture<StompSession> sessionFuture = new CompletableFuture<>();
        stompClient.connectAsync(wsUrl, new StompSessionHandlerAdapter() {
            @Override
            public void afterConnected(StompSession session, StompHeaders connectedHeaders) {
                sessionFuture.complete(session);
            }

            @Override
            public void handleException(StompSession session, StompCommand command, StompHeaders headers, byte[] payload, Throwable exception) {
                sessionFuture.completeExceptionally(exception);
            }
        });

        StompSession session = sessionFuture.get(5, TimeUnit.SECONDS);
        assertNotNull(session);
        assertTrue(session.isConnected());

        // 2. Subscribe to the org-specific alerts topic
        session.subscribe("/topic/org/global-org/alerts", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return AlertEvent.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                receivedAlerts.offer((AlertEvent) payload);
            }
        });

        // Allow some time for the subscription to register on the server
        Thread.sleep(500);

        // 3. Trigger a new alert via AlertService and verify client receives it
        AlertEvent testAlert = AlertEvent.builder()
                .orgId("global-org")
                .severity("CRITICAL")
                .title("Integration Test Alert")
                .message("This is a test alert to verify WebSocket push.")
                .build();

        alertService.triggerAlert(testAlert);

        AlertEvent received = receivedAlerts.poll(5, TimeUnit.SECONDS);
        assertNotNull(received, "Should have received the triggered alert over WebSocket");
        assertEquals("Integration Test Alert", received.getTitle());
        assertEquals("CRITICAL", received.getSeverity());
        assertEquals("OPEN", received.getStatus());

        // 4. Send a claim message over STOMP to /app/alert.claim
        String alertId = received.getId();
        
        // Let's send the correct payload map
        java.util.Map<String, String> claimPayload = java.util.Map.of(
                "alertId", alertId,
                "username", "Test_SRE_User"
        );
        session.send("/app/alert.claim", claimPayload);

        // 5. Verify the client receives the updated alert with status CLAIMED
        AlertEvent updatedReceived = receivedAlerts.poll(5, TimeUnit.SECONDS);
        assertNotNull(updatedReceived, "Should have received the updated alert over WebSocket");
        assertEquals(alertId, updatedReceived.getId());
        assertEquals("CLAIMED", updatedReceived.getStatus());
        assertEquals("Test_SRE_User", updatedReceived.getClaimedBy());

        session.disconnect();
    }
}
