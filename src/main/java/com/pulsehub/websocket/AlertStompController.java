package com.pulsehub.websocket;

import com.pulsehub.domain.AlertEvent;
import com.pulsehub.service.AlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class AlertStompController {

    private static final Logger log = LoggerFactory.getLogger(AlertStompController.class);
    private final AlertService alertService;

    public AlertStompController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Handles client acknowledgment (claiming) of an alert.
     * Destination: /app/alert.claim
     */
    @MessageMapping("/alert.claim")
    public void claimAlert(@Payload Map<String, String> payload, SimpMessageHeaderAccessor headerAccessor) {
        String alertId = payload.get("alertId");
        String username = payload.get("username");
        
        log.info("Received claim request for alert {} from user {} (Session: {})", 
                alertId, username, headerAccessor.getSessionId());
        
        if (alertId != null && username != null) {
            alertService.claimAlert(alertId, username);
        }
    }

    @MessageMapping("/alert.resolve")
    public void resolveAlert(@Payload Map<String, String> payload, SimpMessageHeaderAccessor headerAccessor) {
        String alertId = payload.get("alertId");
        String username = payload.get("username");
        log.info("Resolved alert {} by user {} (Session: {})", alertId, username, headerAccessor.getSessionId());
        if (alertId != null && username != null) {
            alertService.resolveAlert(alertId, username);
        }
    }
}
