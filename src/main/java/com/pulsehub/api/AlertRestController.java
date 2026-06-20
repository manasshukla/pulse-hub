package com.pulsehub.api;

import com.pulsehub.domain.AlertEvent;
import com.pulsehub.service.AlertService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "*")
public class AlertRestController {

    private final AlertService alertService;

    public AlertRestController(AlertService alertService) {
        this.alertService = alertService;
    }

    /**
     * Fetch all active alerts.
     * This is called by the client on page load to fetch existing state.
     */
    @GetMapping
    public ResponseEntity<Collection<AlertEvent>> getActiveAlerts() {
        return ResponseEntity.ok(alertService.getActiveAlerts());
    }

    /**
     * Trigger a new alert manually.
     * Great for testing and demonstrating the push flow!
     */
    @PostMapping
    public ResponseEntity<AlertEvent> triggerAlert(@RequestBody AlertEvent alert) {
        if (alert.getOrgId() == null) {
            alert.setOrgId("global-org");
        }
        if (alert.getSeverity() == null) {
            alert.setSeverity("HIGH");
        }
        AlertEvent created = alertService.triggerAlert(alert);
        return ResponseEntity.ok(created);
    }
}
