package com.industrial.ops.repository;

import com.industrial.ops.domain.Alert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {

    long countByAcknowledgedFalse();

    List<Alert> findTop100ByOrderByCreatedAtDesc();

    List<Alert> findByAcknowledgedFalseOrderByCreatedAtDesc();
}
