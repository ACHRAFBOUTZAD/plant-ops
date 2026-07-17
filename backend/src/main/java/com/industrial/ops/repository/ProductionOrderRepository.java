package com.industrial.ops.repository;

import com.industrial.ops.domain.OrderStatus;
import com.industrial.ops.domain.ProductionOrder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductionOrderRepository extends JpaRepository<ProductionOrder, Long> {

    Optional<ProductionOrder> findByOrderNumber(String orderNumber);

    long countByStatus(OrderStatus status);
}
