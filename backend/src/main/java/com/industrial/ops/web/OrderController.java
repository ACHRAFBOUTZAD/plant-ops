package com.industrial.ops.web;

import com.industrial.ops.domain.ProductionOrder;
import com.industrial.ops.repository.ProductionOrderRepository;
import com.industrial.ops.web.dto.CreateOrderRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final ProductionOrderRepository orderRepository;

    public OrderController(ProductionOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @GetMapping
    public List<ProductionOrder> all() {
        return orderRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @PostMapping
    public ResponseEntity<ProductionOrder> create(@Valid @RequestBody CreateOrderRequest request) {
        if (orderRepository.findByOrderNumber(request.orderNumber()).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        ProductionOrder order = orderRepository.save(
                new ProductionOrder(request.orderNumber(), request.product(), request.quantity()));
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }
}
