package com.industrial.ops.messaging;

import com.industrial.ops.config.KafkaTopicsConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class StationEventProducer {

    private static final Logger log = LoggerFactory.getLogger(StationEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public StationEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publish(StationEventMessage event) {
        String payload = objectMapper.writeValueAsString(event);
        // Key by station so events for one station stay ordered within a partition.
        kafkaTemplate.send(KafkaTopicsConfig.STATION_EVENTS_TOPIC, event.stationCode(), payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish event for station {}", event.stationCode(), ex);
                    } else {
                        log.debug("Published {} event for station {}", event.eventType(), event.stationCode());
                    }
                });
    }
}
