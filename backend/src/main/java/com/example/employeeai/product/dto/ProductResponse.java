package com.example.employeeai.product.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
        Long id,
        String sku,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        boolean active,
        String imageUrl,
        Instant createdAt,
        Instant updatedAt
) {
}
