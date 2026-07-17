package com.industrial.ops.service;

import com.industrial.ops.domain.Alert;
import com.industrial.ops.domain.AlertSeverity;
import com.industrial.ops.domain.EventType;
import com.industrial.ops.domain.OrderStatus;
import com.industrial.ops.domain.ProductionOrder;
import com.industrial.ops.domain.Station;
import com.industrial.ops.domain.StationEvent;
import com.industrial.ops.domain.StationStatus;
import com.industrial.ops.messaging.StationEventMessage;
import com.industrial.ops.repository.AlertRepository;
import com.industrial.ops.repository.ProductionOrderRepository;
import com.industrial.ops.repository.StationEventRepository;
import com.industrial.ops.repository.StationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

@ExtendWith(MockitoExtension.class)
class EventProcessingServiceTest {

    @Mock
    private StationRepository stationRepository;
    @Mock
    private ProductionOrderRepository orderRepository;
    @Mock
    private StationEventRepository eventRepository;
    @Mock
    private AlertRepository alertRepository;
    @Mock
    private LiveBroadcastService liveBroadcastService;

    private EventProcessingService service;

    private Station station;

    @BeforeEach
    void setUp() {
        service = new EventProcessingService(stationRepository, orderRepository,
                eventRepository, alertRepository, liveBroadcastService);
        ReflectionTestUtils.setField(service, "cycleTimeWarningMs", 15000L);

        station = new Station("ST-01", "CNC Milling", "Machining");
        lenient().when(stationRepository.findById("ST-01")).thenReturn(Optional.of(station));
        lenient().when(stationRepository.save(any(Station.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(eventRepository.save(any(StationEvent.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(alertRepository.save(any(Alert.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(orderRepository.save(any(ProductionOrder.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void cycleCompletedUpdatesStationAndOrderProgress() {
        ProductionOrder order = new ProductionOrder("ORD-1", "Widget", 2);
        when(orderRepository.findByOrderNumber("ORD-1")).thenReturn(Optional.of(order));

        service.process(new StationEventMessage("ST-01", "ORD-1", EventType.CYCLE_COMPLETED,
                StationStatus.RUNNING, 8000L, Instant.now()));

        assertThat(station.getStatus()).isEqualTo(StationStatus.RUNNING);
        assertThat(station.getLastCycleTimeMs()).isEqualTo(8000L);
        assertThat(order.getCompletedQuantity()).isEqualTo(1);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.IN_PROGRESS);
        verify(liveBroadcastService).broadcastStation(station);
        verify(liveBroadcastService).broadcastOrder(order);
        verify(alertRepository, never()).save(any());
    }

    @Test
    void orderIsCompletedWhenQuantityReached() {
        ProductionOrder order = new ProductionOrder("ORD-1", "Widget", 1);
        when(orderRepository.findByOrderNumber("ORD-1")).thenReturn(Optional.of(order));

        service.process(new StationEventMessage("ST-01", "ORD-1", EventType.CYCLE_COMPLETED,
                StationStatus.RUNNING, 8000L, Instant.now()));

        assertThat(order.getStatus()).isEqualTo(OrderStatus.COMPLETED);
        assertThat(order.getCompletedQuantity()).isEqualTo(1);
    }

    @Test
    void stationDownRaisesCriticalAlert() {
        service.process(new StationEventMessage("ST-01", null, EventType.STATUS_CHANGED,
                StationStatus.DOWN, null, Instant.now()));

        ArgumentCaptor<Alert> captor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(captor.capture());
        assertThat(captor.getValue().getSeverity()).isEqualTo(AlertSeverity.CRITICAL);
        assertThat(captor.getValue().getStationCode()).isEqualTo("ST-01");
        verify(liveBroadcastService).broadcastAlert(any(Alert.class));
    }

    @Test
    void slowCycleRaisesWarningAlert() {
        service.process(new StationEventMessage("ST-01", null, EventType.CYCLE_COMPLETED,
                StationStatus.RUNNING, 20000L, Instant.now()));

        ArgumentCaptor<Alert> captor = ArgumentCaptor.forClass(Alert.class);
        verify(alertRepository).save(captor.capture());
        assertThat(captor.getValue().getSeverity()).isEqualTo(AlertSeverity.WARNING);
    }

    @Test
    void unknownStationStillPersistsEvent() {
        when(stationRepository.findById("ST-99")).thenReturn(Optional.empty());

        service.process(new StationEventMessage("ST-99", null, EventType.STATUS_CHANGED,
                StationStatus.IDLE, null, Instant.now()));

        verify(eventRepository).save(any(StationEvent.class));
        verify(liveBroadcastService, never()).broadcastStation(any());
    }
}
