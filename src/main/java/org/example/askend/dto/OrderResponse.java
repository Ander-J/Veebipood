package org.example.askend.dto;

import org.example.askend.entity.OrderStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        OrderStatus status,
        Instant createdAt,
        BigDecimal total,
        List<ProductResponse> products) {
}
