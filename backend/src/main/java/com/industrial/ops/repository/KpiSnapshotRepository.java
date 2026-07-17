package com.industrial.ops.repository;

import com.industrial.ops.domain.KpiSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface KpiSnapshotRepository extends JpaRepository<KpiSnapshot, Long> {

    List<KpiSnapshot> findByCapturedAtAfterOrderByCapturedAtAsc(Instant after);
}
