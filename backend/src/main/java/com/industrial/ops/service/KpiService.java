package com.industrial.ops.service;

import com.industrial.ops.domain.EventType;
import com.industrial.ops.domain.KpiSnapshot;
import com.industrial.ops.domain.OrderStatus;
import com.industrial.ops.domain.StationStatus;
import com.industrial.ops.repository.AlertRepository;
import com.industrial.ops.repository.KpiSnapshotRepository;
import com.industrial.ops.repository.ProductionOrderRepository;
import com.industrial.ops.repository.StationEventRepository;
import com.industrial.ops.repository.StationRepository;
import com.industrial.ops.web.dto.KpiSummaryDto;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class KpiService {

    private final StationRepository stationRepository;
    private final ProductionOrderRepository orderRepository;
    private final StationEventRepository eventRepository;
    private final AlertRepository alertRepository;
    private final KpiSnapshotRepository kpiSnapshotRepository;
    private final LiveBroadcastService liveBroadcastService;

    public KpiService(StationRepository stationRepository,
                      ProductionOrderRepository orderRepository,
                      StationEventRepository eventRepository,
                      AlertRepository alertRepository,
                      KpiSnapshotRepository kpiSnapshotRepository,
                      LiveBroadcastService liveBroadcastService) {
        this.stationRepository = stationRepository;
        this.orderRepository = orderRepository;
        this.eventRepository = eventRepository;
        this.alertRepository = alertRepository;
        this.kpiSnapshotRepository = kpiSnapshotRepository;
        this.liveBroadcastService = liveBroadcastService;
    }

    public KpiSummaryDto currentSummary() {
        Instant hourAgo = Instant.now().minus(Duration.ofHours(1));
        long throughput = eventRepository.countByEventTypeAndTimestampAfter(EventType.CYCLE_COMPLETED, hourAgo);
        Double avgCycleTime = eventRepository.averageCycleTimeSince(EventType.CYCLE_COMPLETED, hourAgo);
        return new KpiSummaryDto(
                throughput,
                avgCycleTime,
                stationRepository.countByStatus(StationStatus.RUNNING),
                stationRepository.countByStatus(StationStatus.DOWN),
                alertRepository.countByAcknowledgedFalse(),
                orderRepository.countByStatus(OrderStatus.IN_PROGRESS),
                Instant.now());
    }

    public List<KpiSnapshot> history(int hours) {
        return kpiSnapshotRepository.findByCapturedAtAfterOrderByCapturedAtAsc(
                Instant.now().minus(Duration.ofHours(hours)));
    }

    /** Persists a KPI snapshot every minute and pushes the fresh summary to the dashboard. */
    @Scheduled(fixedRateString = "${app.kpi.snapshot-interval-ms:60000}")
    public void captureSnapshot() {
        KpiSummaryDto summary = currentSummary();
        kpiSnapshotRepository.save(new KpiSnapshot(
                summary.throughputLastHour(),
                summary.avgCycleTimeMsLastHour() != null ? summary.avgCycleTimeMsLastHour() : 0.0,
                summary.runningStations(),
                summary.downStations(),
                summary.openAlerts(),
                summary.activeOrders(),
                summary.capturedAt()));
        liveBroadcastService.broadcastKpis(summary);
    }
}
