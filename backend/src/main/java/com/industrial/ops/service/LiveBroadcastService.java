package com.industrial.ops.service;

import com.industrial.ops.domain.Alert;
import com.industrial.ops.domain.ProductionOrder;
import com.industrial.ops.domain.Station;
import com.industrial.ops.domain.StationEvent;
import com.industrial.ops.web.dto.KpiSummaryDto;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Pushes live updates to STOMP topics consumed by the Next.js dashboard.
 */
@Service
public class LiveBroadcastService {

    public static final String TOPIC_EVENTS = "/topic/events";
    public static final String TOPIC_STATIONS = "/topic/stations";
    public static final String TOPIC_ORDERS = "/topic/orders";
    public static final String TOPIC_ALERTS = "/topic/alerts";
    public static final String TOPIC_KPIS = "/topic/kpis";

    private final SimpMessagingTemplate messagingTemplate;

    public LiveBroadcastService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastEvent(StationEvent event) {
        messagingTemplate.convertAndSend(TOPIC_EVENTS, event);
    }

    public void broadcastStation(Station station) {
        messagingTemplate.convertAndSend(TOPIC_STATIONS, station);
    }

    public void broadcastOrder(ProductionOrder order) {
        messagingTemplate.convertAndSend(TOPIC_ORDERS, order);
    }

    public void broadcastAlert(Alert alert) {
        messagingTemplate.convertAndSend(TOPIC_ALERTS, alert);
    }

    public void broadcastKpis(KpiSummaryDto summary) {
        messagingTemplate.convertAndSend(TOPIC_KPIS, summary);
    }
}
