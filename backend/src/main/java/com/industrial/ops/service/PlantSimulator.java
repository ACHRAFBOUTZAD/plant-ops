package com.industrial.ops.service;

import com.industrial.ops.domain.EventType;
import com.industrial.ops.domain.OrderStatus;
import com.industrial.ops.domain.ProductionOrder;
import com.industrial.ops.domain.Station;
import com.industrial.ops.domain.StationStatus;
import com.industrial.ops.messaging.StationEventMessage;
import com.industrial.ops.messaging.StationEventProducer;
import com.industrial.ops.repository.ProductionOrderRepository;
import com.industrial.ops.repository.StationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.Random;

/**
 * Emits realistic station events into Kafka so the platform runs end-to-end
 * without a physical plant. Disable with {@code app.simulator.enabled=false}.
 */
@Component
@ConditionalOnProperty(value = "app.simulator.enabled", havingValue = "true", matchIfMissing = true)
public class PlantSimulator {

    private static final Logger log = LoggerFactory.getLogger(PlantSimulator.class);

    private final StationRepository stationRepository;
    private final ProductionOrderRepository orderRepository;
    private final StationEventProducer producer;
    private final Random random = new Random();

    public PlantSimulator(StationRepository stationRepository,
                          ProductionOrderRepository orderRepository,
                          StationEventProducer producer) {
        this.stationRepository = stationRepository;
        this.orderRepository = orderRepository;
        this.producer = producer;
    }

    @Scheduled(fixedRateString = "${app.simulator.interval-ms:3000}", initialDelay = 10000)
    public void emitEvents() {
        List<Station> stations = stationRepository.findAll();
        if (stations.isEmpty()) {
            return;
        }
        List<ProductionOrder> openOrders = orderRepository.findAll().stream()
                .filter(o -> o.getStatus() == OrderStatus.QUEUED || o.getStatus() == OrderStatus.IN_PROGRESS)
                .toList();

        Station station = stations.get(random.nextInt(stations.size()));
        String orderNumber = openOrders.isEmpty() ? null
                : openOrders.get(random.nextInt(openOrders.size())).getOrderNumber();

        StationEventMessage event = nextEvent(station, orderNumber);
        log.debug("Simulator emitting {} for {}", event.eventType(), station.getCode());
        producer.publish(event);
    }

    private StationEventMessage nextEvent(Station station, String orderNumber) {
        int roll = random.nextInt(100);
        Instant now = Instant.now();
        if (roll < 70) {
            // Normal production cycle: 5-18s, occasionally slow enough to trip the alert rule.
            long cycleTime = 5000 + random.nextInt(13000);
            return new StationEventMessage(station.getCode(), orderNumber, EventType.CYCLE_COMPLETED,
                    StationStatus.RUNNING, cycleTime, now);
        } else if (roll < 78) {
            return new StationEventMessage(station.getCode(), orderNumber, EventType.ORDER_STARTED,
                    StationStatus.RUNNING, null, now);
        } else if (roll < 90) {
            return new StationEventMessage(station.getCode(), null, EventType.STATUS_CHANGED,
                    StationStatus.IDLE, null, now);
        } else if (roll < 96) {
            return new StationEventMessage(station.getCode(), null, EventType.STATUS_CHANGED,
                    StationStatus.DOWN, null, now);
        } else {
            return new StationEventMessage(station.getCode(), null, EventType.STATUS_CHANGED,
                    StationStatus.MAINTENANCE, null, now);
        }
    }
}
