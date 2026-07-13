package com.example.employeeai.order.dto;

import com.example.employeeai.order.PaymentMethod;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(
        @NotNull PaymentMethod paymentMethod,
        String note
) {
}
