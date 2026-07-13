package com.example.employeeai.rag.dto;

public record RagSourceResponse(
        Long documentId,
        String title,
        int chunkIndex,
        double score,
        String preview
) {
}
