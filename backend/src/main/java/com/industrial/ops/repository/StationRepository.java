package com.industrial.ops.repository;

import com.industrial.ops.domain.Station;
import com.industrial.ops.domain.StationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StationRepository extends JpaRepository<Station, String> {

    int countByStatus(StationStatus status);
}
