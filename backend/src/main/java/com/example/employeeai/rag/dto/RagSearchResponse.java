package com.example.employeeai.rag.dto;

import java.util.List;

public record RagSearchResponse(
        String query,
        boolean embeddingsUsed,
        List<RagSourceResponse> matches
) {
}
