package com.pulsehub.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertEvent {
    private String id;
    private String orgId;
    private String severity; // CRITICAL, HIGH, MEDIUM, LOW
    private String title;
    private String message;
    private String status; // OPEN, CLAIMED, RESOLVED
    private String claimedBy;
    private String resolvedBy;
    private String timestamp;
}
