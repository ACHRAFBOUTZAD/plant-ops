package com.industrial.ops.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicsConfig {

    public static final String STATION_EVENTS_TOPIC = "station-events";

    @Bean
    public NewTopic stationEventsTopic() {
        return TopicBuilder.name(STATION_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
