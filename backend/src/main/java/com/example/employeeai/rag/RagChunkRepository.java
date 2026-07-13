package com.example.employeeai.rag;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RagChunkRepository extends JpaRepository<RagChunk, Long> {

    List<RagChunk> findAllByDocumentIdOrderByChunkIndex(Long documentId);
}
