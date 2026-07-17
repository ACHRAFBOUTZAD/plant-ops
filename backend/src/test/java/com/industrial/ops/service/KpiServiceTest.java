package com.industrial.ops.service;

import com.industrial.ops.domain.EventType;
import com.industrial.ops.domain.OrderStatus;
import com.industrial.ops.domain.StationStatus;
import com.industrial.ops.repository.AlertRepository;
import com.industrial.ops.repository.KpiSnapshotRepository;
import com.industrial.ops.repository.ProductionOrderRepository;
import com.industrial.ops.repository.StationEventRepository;
import com.industrial.ops.repository.StationRepository;
import com.industrial.ops.web.dto.KpiSummaryDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KpiServiceTest {

    @Mock
    private StationRepository stationRepository;
    @Mock
    private ProductionOrderRepository orderRepository;
    @Mock
    private StationEventRepository eventRepository;
    @Mock
    private AlertRepository alertRepository;
    @Mock
    private KpiSnapshotRepository kpiSnapshotRepository;
    @Mock
    private LiveBroadcastService liveBroadcastService;

    @InjectMocks
    private KpiService kpiService;

    @Test
    void summaryAggregatesRepositoryCounts() {
        when(eventRepository.countByEventTypeAndTimestampAfter(eq(EventType.CYCLE_COMPLETED), any(Instant.class)))
                .thenReturn(42L);
        when(eventRepository.averageCycleTimeSince(eq(EventType.CYCLE_COMPLETED), any(Instant.class)))
                .thenReturn(9500.0);
        when(stationRepository.countByStatus(StationStatus.RUNNING)).thenReturn(4);
        when(stationRepository.countByStatus(StationStatus.DOWN)).thenReturn(1);
        when(alertRepository.countByAcknowledgedFalse()).thenReturn(3L);
        when(orderRepository.countByStatus(OrderStatus.IN_PROGRESS)).thenReturn(2L);

        KpiSummaryDto summary = kpiService.currentSummary();

        assertThat(summary.throughputLastHour()).isEqualTo(42L);
        assertThat(summary.avgCycleTimeMsLastHour()).isEqualTo(9500.0);
        assertThat(summary.runningStations()).isEqualTo(4);
        assertThat(summary.downStations()).isEqualTo(1);
        assertThat(summary.openAlerts()).isEqualTo(3L);
        assertThat(summary.activeOrders()).isEqualTo(2L);
        assertThat(summary.capturedAt()).isNotNull();
    }
}
