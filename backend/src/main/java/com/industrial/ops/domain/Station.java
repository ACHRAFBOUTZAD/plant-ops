package com.industrial.ops.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "stations")
public class Station {

    @Id
    private String code;

    private String name;

    private String zone;

    @Enumerated(EnumType.STRING)
    private StationStatus status = StationStatus.IDLE;

    private Instant lastEventAt;

    private Long lastCycleTimeMs;

    protected Station() {
    }

    public Station(String code, String name, String zone) {
        this.code = code;
        this.name = name;
        this.zone = zone;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getZone() {
        return zone;
    }

    public StationStatus getStatus() {
        return status;
    }

    public void setStatus(StationStatus status) {
        this.status = status;
    }

    public Instant getLastEventAt() {
        return lastEventAt;
    }

    public void setLastEventAt(Instant lastEventAt) {
        this.lastEventAt = lastEventAt;
    }

    public Long getLastCycleTimeMs() {
        return lastCycleTimeMs;
    }

    public void setLastCycleTimeMs(Long lastCycleTimeMs) {
        this.lastCycleTimeMs = lastCycleTimeMs;
    }
}
