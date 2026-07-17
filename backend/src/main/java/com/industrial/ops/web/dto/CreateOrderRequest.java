package com.industrial.ops.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateOrderRequest(
        @NotBlank String orderNumber,
        @NotBlank String product,
        @Min(1) int quantity) {
}
