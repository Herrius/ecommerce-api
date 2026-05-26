package com.enrique.ecommerce.order.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        String status,
        BigDecimal total,
        List<OrderItemResponse> items,
        OffsetDateTime createdAt
) {
}
