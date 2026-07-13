package com.example.employeeai.rag.dto;

import java.util.List;

public record RagChatResponse(
        String answer,
        boolean embeddingsUsed,
        List<RagSourceResponse> sources
) {
}
