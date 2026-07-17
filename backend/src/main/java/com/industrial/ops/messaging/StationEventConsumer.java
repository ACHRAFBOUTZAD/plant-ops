package com.industrial.ops.messaging;

import com.industrial.ops.config.KafkaTopicsConfig;
import com.industrial.ops.service.EventProcessingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class StationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(StationEventConsumer.class);

    private final EventProcessingService eventProcessingService;
    private final ObjectMapper objectMapper;

    public StationEventConsumer(EventProcessingService eventProcessingService, ObjectMapper objectMapper) {
        this.eventProcessingService = eventProcessingService;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = KafkaTopicsConfig.STATION_EVENTS_TOPIC, groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(String payload) {
        try {
            StationEventMessage event = objectMapper.readValue(payload, StationEventMessage.class);
            eventProcessingService.process(event);
        } catch (Exception ex) {
            log.error("Failed to process station event payload: {}", payload, ex);
        }
    }
}
