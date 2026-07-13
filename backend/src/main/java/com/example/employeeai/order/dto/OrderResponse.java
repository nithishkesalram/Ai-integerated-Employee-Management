package com.example.employeeai.order.dto;

import com.example.employeeai.order.OrderStatus;
import com.example.employeeai.order.PaymentStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record OrderResponse(
        Long id,
        String orderNumber,
        String customerName,
        String customerEmail,
        String createdByEmail,
        OrderStatus status,
        PaymentStatus paymentStatus,
        String paymentReference,
        BigDecimal totalAmount,
        List<OrderItemResponse> items,
        Instant createdAt,
        Instant updatedAt
) {
}
