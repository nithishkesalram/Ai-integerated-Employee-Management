package com.example.employeeai.order.dto;

import com.example.employeeai.order.OrderStatus;
import com.example.employeeai.order.PaymentStatus;

public record PaymentResponse(
        Long orderId,
        String orderNumber,
        OrderStatus orderStatus,
        PaymentStatus paymentStatus,
        String paymentReference,
        String message
) {
}
