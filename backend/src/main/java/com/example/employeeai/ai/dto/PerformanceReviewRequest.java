package com.example.employeeai.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PerformanceReviewRequest(
        @NotNull Long employeeId,
        @NotBlank @Size(max = 2000) String achievements,
        @Size(max = 2000) String improvementAreas,
        @Size(max = 1000) String goals,
        @Size(max = 80) String reviewPeriod
) {
}
