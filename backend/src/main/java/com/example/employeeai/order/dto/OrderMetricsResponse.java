package com.example.employeeai.order.dto;

import java.math.BigDecimal;

public record OrderMetricsResponse(
        long totalOrders,
        long paidOrders,
        long pendingPayments,
        long failedPayments,
        BigDecimal paidRevenue
) {
}
