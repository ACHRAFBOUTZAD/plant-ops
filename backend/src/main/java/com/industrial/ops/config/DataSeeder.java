package com.industrial.ops.config;

import com.industrial.ops.domain.ProductionOrder;
import com.industrial.ops.domain.Station;
import com.industrial.ops.repository.ProductionOrderRepository;
import com.industrial.ops.repository.StationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    public ApplicationRunner seedData(StationRepository stationRepository,
                                      ProductionOrderRepository orderRepository) {
        return args -> {
            if (stationRepository.count() == 0) {
                stationRepository.saveAll(List.of(
                        new Station("ST-01", "CNC Milling", "Machining"),
                        new Station("ST-02", "Lathe Cell", "Machining"),
                        new Station("ST-03", "Welding Robot", "Assembly"),
                        new Station("ST-04", "Assembly Line A", "Assembly"),
                        new Station("ST-05", "Paint Booth", "Finishing"),
                        new Station("ST-06", "Quality Control", "Inspection")));
                log.info("Seeded {} stations", stationRepository.count());
            }
            if (orderRepository.count() == 0) {
                orderRepository.saveAll(List.of(
                        new ProductionOrder("ORD-1001", "Gearbox Housing", 50),
                        new ProductionOrder("ORD-1002", "Drive Shaft", 120),
                        new ProductionOrder("ORD-1003", "Brake Caliper", 80),
                        new ProductionOrder("ORD-1004", "Hydraulic Pump", 40)));
                log.info("Seeded {} production orders", orderRepository.count());
            }
        };
    }
}
