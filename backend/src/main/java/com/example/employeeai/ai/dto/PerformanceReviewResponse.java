package com.example.employeeai.ai.dto;

public record PerformanceReviewResponse(
        Long employeeId,
        String employeeName,
        String review
) {
}
