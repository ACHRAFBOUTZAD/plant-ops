package com.industrial.ops.repository;

import com.industrial.ops.domain.EventType;
import com.industrial.ops.domain.StationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface StationEventRepository extends JpaRepository<StationEvent, Long> {

    long countByEventTypeAndTimestampAfter(EventType eventType, Instant after);

    List<StationEvent> findTop50ByOrderByTimestampDesc();

    @Query("select avg(e.cycleTimeMs) from StationEvent e where e.eventType = :type and e.timestamp > :after")
    Double averageCycleTimeSince(@Param("type") EventType type, @Param("after") Instant after);

    @Query("""
            select e.stationCode as stationCode, avg(e.cycleTimeMs) as avgCycleTimeMs, count(e) as cycles
            from StationEvent e
            where e.eventType = com.industrial.ops.domain.EventType.CYCLE_COMPLETED and e.timestamp > :after
            group by e.stationCode
            order by e.stationCode
            """)
    List<StationCycleStats> cycleStatsByStationSince(@Param("after") Instant after);

    interface StationCycleStats {
        String getStationCode();

        Double getAvgCycleTimeMs();

        Long getCycles();
    }
}
