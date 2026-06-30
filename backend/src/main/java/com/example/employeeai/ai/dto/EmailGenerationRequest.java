package com.example.employeeai.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record EmailGenerationRequest(
        @NotBlank @Size(max = 120) String purpose,
        @Size(max = 120) String recipientName,
        @Size(max = 120) String tone,
        @NotBlank @Size(max = 2000) String context
) {
}
