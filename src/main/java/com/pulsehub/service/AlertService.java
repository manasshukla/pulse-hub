package com.pulsehub.service;

import com.pulsehub.domain.AlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@EnableScheduling
@RequiredArgsConstructor // Generates constructor for our final fields (RedisTemplate)
public class AlertService {

    private static final String REDIS_CHANNEL = "pubsub:alerts";

    // In-memory alert store (each instance maintains its own local cache)
    private final Map<String, AlertEvent> activeAlerts = new ConcurrentHashMap<>();

    // Inject RedisTemplate instead of SimpMessagingTemplate!
    private final RedisTemplate<String, Object> redisTemplate;

    private final List<String> mockTitles = Arrays.asList(
            "Database Connection Pool Saturation",
            "High CPU Usage on payment-service",
            "Redis Out of Memory",
            "Elasticsearch Cluster Red Status",
            "API Gateway Latency Spike",
            "Disk Space Low on log-server"
    );

    // Seed initial alerts (called on startup)
    @jakarta.annotation.PostConstruct
    public void init() {
        seedInitialAlerts();
    }

    private void seedInitialAlerts() {
        AlertEvent alert1 = AlertEvent.builder()
                .id(UUID.randomUUID().toString())
                .orgId("global-org")
                .severity("CRITICAL")
                .title("Database Connection Pool Saturation")
                .message("HikariCP connection pool is 98% saturated on main-db.")
                .status("OPEN")
                .timestamp(Instant.now().toString())
                .build();

        AlertEvent alert2 = AlertEvent.builder()
                .id(UUID.randomUUID().toString())
                .orgId("global-org")
                .severity("HIGH")
                .title("API Gateway Latency Spike")
                .message("Average response time of /checkout endpoint exceeded 2500ms.")
                .status("OPEN")
                .timestamp(Instant.now().minusSeconds(300).toString())
                .build();

        activeAlerts.put(alert1.getId(), alert1);
        activeAlerts.put(alert2.getId(), alert2);
    }

    public Collection<AlertEvent> getActiveAlerts() {
        return activeAlerts.values();
    }

    public AlertEvent triggerAlert(AlertEvent alert) {
        if (alert.getId() == null) {
            alert.setId(UUID.randomUUID().toString());
        }
        if (alert.getTimestamp() == null) {
            alert.setTimestamp(Instant.now().toString());
        }
        alert.setStatus("OPEN");

        // Update local cache
        activeAlerts.put(alert.getId(), alert);

        log.info("Triggering alert -> Publishing to Redis Backplane: {}", alert.getTitle());

        // CRITICAL CHANGE: Publish to Redis instead of local WebSockets!
        redisTemplate.convertAndSend(REDIS_CHANNEL, alert);

        return alert;
    }

    public void claimAlert(String alertId, String username) {
        AlertEvent alert = activeAlerts.get(alertId);
        if (alert != null && "OPEN".equals(alert.getStatus())) {
            alert.setStatus("CLAIMED");
            alert.setClaimedBy(username);

            log.info("Claiming alert {} -> Publishing to Redis Backplane", alertId);

            // Update local cache
            activeAlerts.put(alertId, alert);

            // CRITICAL CHANGE: Publish to Redis instead of local WebSockets!
            redisTemplate.convertAndSend(REDIS_CHANNEL, alert);
        }
    }

    public void resolveAlert(String alertId, String username) {
        AlertEvent alert = activeAlerts.get(alertId);
        if (alert != null && "CLAIMED".equalsIgnoreCase(alert.getStatus())) {
            alert.setStatus("RESOLVED");
            alert.setClaimedBy(username);

            log.info("Resolving alert {} -> Publishing to Redis Backplane", alertId);

            // Update local cache
            activeAlerts.put(alertId, alert);

            // CRITICAL CHANGE: Publish to Redis instead of local WebSockets!
            redisTemplate.convertAndSend(REDIS_CHANNEL, alert);
        }
    }

    @Scheduled(fixedDelay = 30000)
    public void simulateSystemAlert() {
        if (activeAlerts.size() > 10) {
            activeAlerts.clear();
            seedInitialAlerts();
        }

        Random rand = new Random();
        String severity = Arrays.asList("LOW", "MEDIUM", "HIGH", "CRITICAL").get(rand.nextInt(4));
        String title = mockTitles.get(rand.nextInt(mockTitles.size()));

        AlertEvent alert = AlertEvent.builder()
                .orgId("global-org")
                .severity(severity)
                .title(title)
                .message("Automated simulation alert triggered by system health monitor.")
                .build();

        triggerAlert(alert);
    }
}