package com.industrial.ops.web.dto;

import java.time.Instant;

public record KpiSummaryDto(
        long throughputLastHour,
        Double avgCycleTimeMsLastHour,
        int runningStations,
        int downStations,
        long openAlerts,
        long activeOrders,
        Instant capturedAt) {
}
