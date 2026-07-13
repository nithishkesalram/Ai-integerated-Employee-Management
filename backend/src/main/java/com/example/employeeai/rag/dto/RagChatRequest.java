package com.example.employeeai.rag.dto;

import jakarta.validation.constraints.NotBlank;

public record RagChatRequest(
        @NotBlank String question,
        Integer limit
) {
}
