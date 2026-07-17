package com.industrial.ops.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "kpi_snapshots", indexes = @Index(name = "idx_kpi_captured", columnList = "capturedAt"))
public class KpiSnapshot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Units completed in the window preceding this snapshot. */
    private long throughput;

    private double avgCycleTimeMs;

    private int runningStations;

    private int downStations;

    private long openAlerts;

    private long activeOrders;

    private Instant capturedAt;

    protected KpiSnapshot() {
    }

    public KpiSnapshot(long throughput, double avgCycleTimeMs, int runningStations,
                       int downStations, long openAlerts, long activeOrders, Instant capturedAt) {
        this.throughput = throughput;
        this.avgCycleTimeMs = avgCycleTimeMs;
        this.runningStations = runningStations;
        this.downStations = downStations;
        this.openAlerts = openAlerts;
        this.activeOrders = activeOrders;
        this.capturedAt = capturedAt;
    }

    public Long getId() {
        return id;
    }

    public long getThroughput() {
        return throughput;
    }

    public double getAvgCycleTimeMs() {
        return avgCycleTimeMs;
    }

    public int getRunningStations() {
        return runningStations;
    }

    public int getDownStations() {
        return downStations;
    }

    public long getOpenAlerts() {
        return openAlerts;
    }

    public long getActiveOrders() {
        return activeOrders;
    }

    public Instant getCapturedAt() {
        return capturedAt;
    }
}
