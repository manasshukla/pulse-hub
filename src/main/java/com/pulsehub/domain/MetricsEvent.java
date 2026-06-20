package com.pulsehub.domain;

public record MetricsEvent(
    String serverId,
    double cpuUsage,
    double memoryUsage,
    String timestamp
) {}
