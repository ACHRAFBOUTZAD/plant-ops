package com.industrial.ops.service;

import com.industrial.ops.domain.Alert;
import com.industrial.ops.domain.AlertSeverity;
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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/**
 * Consumes station events from Kafka, persists them, applies alert rules and
 * pushes live updates to WebSocket subscribers.
 */
@Service
public class EventProcessingService {

    private static final Logger log = LoggerFactory.getLogger(EventProcessingService.class);

    private final StationRepository stationRepository;
    private final ProductionOrderRepository orderRepository;
    private final StationEventRepository eventRepository;
    private final AlertRepository alertRepository;
    private final LiveBroadcastService liveBroadcastService;

    @Value("${app.alerts.cycle-time-warning-ms:15000}")
    private long cycleTimeWarningMs;

    public EventProcessingService(StationRepository stationRepository,
                                  ProductionOrderRepository orderRepository,
                                  StationEventRepository eventRepository,
                                  AlertRepository alertRepository,
                                  LiveBroadcastService liveBroadcastService) {
        this.stationRepository = stationRepository;
        this.orderRepository = orderRepository;
        this.eventRepository = eventRepository;
        this.alertRepository = alertRepository;
        this.liveBroadcastService = liveBroadcastService;
    }

    @Transactional
    public void process(StationEventMessage message) {
        Instant timestamp = message.timestamp() != null ? message.timestamp() : Instant.now();

        StationEvent event = eventRepository.save(new StationEvent(
                message.stationCode(), message.orderNumber(), message.eventType(),
                message.stationStatus(), message.cycleTimeMs(), timestamp));

        Station station = updateStation(message, timestamp);
        ProductionOrder order = updateOrder(message, timestamp);
        applyAlertRules(message);

        liveBroadcastService.broadcastEvent(event);
        if (station != null) {
            liveBroadcastService.broadcastStation(station);
        }
        if (order != null) {
            liveBroadcastService.broadcastOrder(order);
        }
    }

    private Station updateStation(StationEventMessage message, Instant timestamp) {
        Station station = stationRepository.findById(message.stationCode()).orElse(null);
        if (station == null) {
            log.warn("Received event for unknown station {}", message.stationCode());
            return null;
        }
        if (message.stationStatus() != null) {
            station.setStatus(message.stationStatus());
        }
        if (message.cycleTimeMs() != null) {
            station.setLastCycleTimeMs(message.cycleTimeMs());
        }
        station.setLastEventAt(timestamp);
        return stationRepository.save(station);
    }

    private ProductionOrder updateOrder(StationEventMessage message, Instant timestamp) {
        if (message.orderNumber() == null) {
            return null;
        }
        ProductionOrder order = orderRepository.findByOrderNumber(message.orderNumber()).orElse(null);
        if (order == null) {
            return null;
        }
        switch (message.eventType()) {
            case ORDER_STARTED -> {
                order.setStatus(OrderStatus.IN_PROGRESS);
                order.setCurrentStationCode(message.stationCode());
            }
            case CYCLE_COMPLETED -> {
                order.setCompletedQuantity(Math.min(order.getQuantity(), order.getCompletedQuantity() + 1));
                order.setCurrentStationCode(message.stationCode());
                if (order.getStatus() == OrderStatus.QUEUED) {
                    order.setStatus(OrderStatus.IN_PROGRESS);
                }
                if (order.getCompletedQuantity() >= order.getQuantity()) {
                    order.setStatus(OrderStatus.COMPLETED);
                }
            }
            case ORDER_COMPLETED -> order.setStatus(OrderStatus.COMPLETED);
            default -> {
                return null;
            }
        }
        order.setUpdatedAt(timestamp);
        return orderRepository.save(order);
    }

    private void applyAlertRules(StationEventMessage message) {
        if (message.stationStatus() == StationStatus.DOWN) {
            saveAndBroadcastAlert(new Alert(message.stationCode(), AlertSeverity.CRITICAL,
                    "Station " + message.stationCode() + " is DOWN"));
        } else if (message.cycleTimeMs() != null && message.cycleTimeMs() > cycleTimeWarningMs) {
            saveAndBroadcastAlert(new Alert(message.stationCode(), AlertSeverity.WARNING,
                    "Cycle time " + message.cycleTimeMs() + " ms exceeded threshold of "
                            + cycleTimeWarningMs + " ms on " + message.stationCode()));
        }
    }

    private void saveAndBroadcastAlert(Alert alert) {
        liveBroadcastService.broadcastAlert(alertRepository.save(alert));
    }
}
