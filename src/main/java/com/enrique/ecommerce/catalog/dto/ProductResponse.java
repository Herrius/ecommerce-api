package com.enrique.ecommerce.catalog.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        int stock,
        CategoryResponse category,
        OffsetDateTime createdAt
) {
}
