package com.example.employeeai.rag.dto;

import java.time.Instant;

public record RagDocumentResponse(
        Long id,
        String title,
        String fileName,
        String contentType,
        String uploadedBy,
        int chunkCount,
        Instant createdAt
) {
}
