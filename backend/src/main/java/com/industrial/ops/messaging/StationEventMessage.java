package com.industrial.ops.messaging;

import com.industrial.ops.domain.EventType;
import com.industrial.ops.domain.StationStatus;

import java.time.Instant;

/**
 * Payload exchanged over the Kafka {@code station-events} topic as JSON.
 */
public record StationEventMessage(
        String stationCode,
        String orderNumber,
        EventType eventType,
        StationStatus stationStatus,
        Long cycleTimeMs,
        Instant timestamp) {
}
