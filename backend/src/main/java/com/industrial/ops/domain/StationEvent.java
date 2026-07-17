package com.industrial.ops.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "station_events", indexes = {
        @Index(name = "idx_events_timestamp", columnList = "timestamp"),
        @Index(name = "idx_events_station", columnList = "stationCode")
})
public class StationEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String stationCode;

    private String orderNumber;

    @Enumerated(EnumType.STRING)
    private EventType eventType;

    @Enumerated(EnumType.STRING)
    private StationStatus stationStatus;

    private Long cycleTimeMs;

    private Instant timestamp;

    protected StationEvent() {
    }

    public StationEvent(String stationCode, String orderNumber, EventType eventType,
                        StationStatus stationStatus, Long cycleTimeMs, Instant timestamp) {
        this.stationCode = stationCode;
        this.orderNumber = orderNumber;
        this.eventType = eventType;
        this.stationStatus = stationStatus;
        this.cycleTimeMs = cycleTimeMs;
        this.timestamp = timestamp;
    }

    public Long getId() {
        return id;
    }

    public String getStationCode() {
        return stationCode;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public EventType getEventType() {
        return eventType;
    }

    public StationStatus getStationStatus() {
        return stationStatus;
    }

    public Long getCycleTimeMs() {
        return cycleTimeMs;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}
