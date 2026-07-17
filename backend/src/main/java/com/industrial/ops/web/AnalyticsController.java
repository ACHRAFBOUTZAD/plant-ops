package com.industrial.ops.web;

import com.industrial.ops.domain.StationEvent;
import com.industrial.ops.repository.StationEventRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final StationEventRepository eventRepository;

    public AnalyticsController(StationEventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping("/cycle-times")
    public List<StationEventRepository.StationCycleStats> cycleTimesByStation(
            @RequestParam(defaultValue = "24") int hours) {
        return eventRepository.cycleStatsByStationSince(Instant.now().minus(Duration.ofHours(hours)));
    }

    @GetMapping("/events/recent")
    public List<StationEvent> recentEvents() {
        return eventRepository.findTop50ByOrderByTimestampDesc();
    }
}
