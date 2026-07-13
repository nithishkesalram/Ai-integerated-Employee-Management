package com.example.employeeai.rag;

import com.example.employeeai.exception.ApiException;
import com.example.employeeai.rag.dto.RagChatResponse;
import com.example.employeeai.rag.dto.RagDocumentResponse;
import com.example.employeeai.rag.dto.RagSearchResponse;
import com.example.employeeai.rag.dto.RagSourceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);
    private static final int CHUNK_SIZE = 1200;
    private static final int CHUNK_OVERLAP = 180;

    private final RagDocumentRepository documentRepository;
    private final RagChunkRepository chunkRepository;
    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;
    private final Path uploadDir;

    public RagService(RagDocumentRepository documentRepository,
                      RagChunkRepository chunkRepository,
                      ObjectProvider<ChatClient.Builder> chatClientBuilderProvider,
                      ObjectProvider<EmbeddingModel> embeddingModelProvider,
                      @Value("${app.rag-upload-dir}") String uploadDir) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
        this.chatClient = builder == null ? null : builder
                .defaultSystem("You are an enterprise knowledge assistant. Answer only from supplied context and mention when information is missing.")
                .build();
        this.embeddingModel = embeddingModelProvider.getIfAvailable();
        this.uploadDir = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public RagDocumentResponse upload(MultipartFile file, String uploadedBy) {
        if (file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "RAG document is required");
        }
        String fileName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "document.txt" : file.getOriginalFilename());
        if (!isTextDocument(fileName, file.getContentType())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only .txt and .md documents are supported for RAG upload");
        }
        try {
            Files.createDirectories(uploadDir);
            Path destination = uploadDir.resolve(UUID.randomUUID() + "-" + fileName).normalize();
            if (!destination.startsWith(uploadDir)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid document filename");
            }
            Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);
            String content = Files.readString(destination, StandardCharsets.UTF_8);
            if (content.isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "RAG document cannot be blank");
            }

            RagDocument document = new RagDocument();
            document.setTitle(titleFrom(fileName));
            document.setFileName(fileName);
            document.setContentType(file.getContentType());
            document.setUploadedBy(uploadedBy);

            List<String> chunks = chunk(content);
            for (int i = 0; i < chunks.size(); i++) {
                RagChunk ragChunk = new RagChunk();
                ragChunk.setChunkIndex(i + 1);
                ragChunk.setContent(chunks.get(i));
                ragChunk.setEmbeddingVector(embeddingFor(chunks.get(i)));
                document.addChunk(ragChunk);
            }
            document.setChunkCount(chunks.size());
            return toDocumentResponse(documentRepository.save(document));
        } catch (IOException exception) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save RAG document");
        }
    }

    @Transactional(readOnly = true)
    public List<RagDocumentResponse> listDocuments() {
        return documentRepository.findAll().stream()
                .sorted(Comparator.comparing(RagDocument::getCreatedAt).reversed())
                .map(this::toDocumentResponse)
                .toList();
    }

    public void deleteDocument(Long id) {
        RagDocument document = documentRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "RAG document not found"));
        documentRepository.delete(document);
    }

    @Transactional(readOnly = true)
    public RagSearchResponse search(String query, Integer requestedLimit) {
        Retrieval retrieval = retrieve(query, requestedLimit);
        return new RagSearchResponse(query, retrieval.embeddingsUsed(), retrieval.sources());
    }

    @Transactional(readOnly = true)
    public RagChatResponse chat(String question, Integer requestedLimit) {
        Retrieval retrieval = retrieve(question, requestedLimit);
        String context = retrieval.chunks().stream()
                .map(scored -> "Source: %s, chunk %d\n%s".formatted(
                        scored.chunk().getDocument().getTitle(),
                        scored.chunk().getChunkIndex(),
                        scored.chunk().getContent()))
                .collect(Collectors.joining("\n---\n"));
        String prompt = """
                Context:
                %s

                Question:
                %s

                Give a helpful answer. Include source titles in plain text. If the answer is not in the context, say what is missing.
                """.formatted(context, question);
        String answer = callAi(prompt, fallbackAnswer(question, retrieval.sources()));
        return new RagChatResponse(answer, retrieval.embeddingsUsed(), retrieval.sources());
    }

    private Retrieval retrieve(String query, Integer requestedLimit) {
        int limit = requestedLimit == null ? 5 : Math.max(1, Math.min(requestedLimit, 10));
        List<RagChunk> chunks = chunkRepository.findAll();
        if (chunks.isEmpty()) {
            return new Retrieval(false, List.of(), List.of());
        }

        boolean embeddingsUsed = false;
        List<ScoredChunk> scored;
        if (embeddingModel != null && chunks.stream().anyMatch(chunk -> chunk.getEmbeddingVector() != null)) {
            try {
                float[] queryVector = embeddingModel.embed(query);
                scored = chunks.stream()
                        .map(chunk -> scoreWithEmbedding(chunk, queryVector))
                        .toList();
                embeddingsUsed = true;
            } catch (RuntimeException exception) {
                log.warn("RAG embedding search failed, using lexical fallback", exception);
                scored = scoreLexically(query, chunks);
            }
        } else {
            scored = scoreLexically(query, chunks);
        }

        List<ScoredChunk> bestChunks = scored.stream()
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(limit)
                .toList();
        List<RagSourceResponse> sources = bestChunks.stream().map(this::toSourceResponse).toList();
        return new Retrieval(embeddingsUsed, bestChunks, sources);
    }

    private ScoredChunk scoreWithEmbedding(RagChunk chunk, float[] queryVector) {
        if (chunk.getEmbeddingVector() == null || chunk.getEmbeddingVector().isBlank()) {
            return new ScoredChunk(chunk, 0);
        }
        return new ScoredChunk(chunk, cosine(queryVector, deserialize(chunk.getEmbeddingVector())));
    }

    private List<ScoredChunk> scoreLexically(String query, List<RagChunk> chunks) {
        Set<String> tokens = tokens(query);
        return chunks.stream()
                .map(chunk -> new ScoredChunk(chunk, lexicalScore(chunk.getContent(), tokens)))
                .toList();
    }

    private double lexicalScore(String content, Set<String> tokens) {
        String lowerContent = content.toLowerCase(Locale.ROOT);
        long hits = tokens.stream().filter(lowerContent::contains).count();
        return tokens.isEmpty() ? 0 : (double) hits / tokens.size();
    }

    private Set<String> tokens(String query) {
        return Arrays.stream(query.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+"))
                .filter(token -> token.length() > 1)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String embeddingFor(String content) {
        if (embeddingModel == null) {
            return null;
        }
        try {
            return serialize(embeddingModel.embed(content));
        } catch (RuntimeException exception) {
            log.warn("Could not create embedding for RAG chunk, lexical search will still work", exception);
            return null;
        }
    }

    private String callAi(String prompt, String fallback) {
        if (chatClient == null) {
            return fallback;
        }
        try {
            String content = chatClient.prompt().user(prompt).call().content();
            return content == null || content.isBlank() ? fallback : content.trim();
        } catch (RuntimeException exception) {
            log.warn("RAG chat failed, returning deterministic fallback", exception);
            return fallback;
        }
    }

    private String fallbackAnswer(String question, List<RagSourceResponse> sources) {
        if (sources.isEmpty()) {
            return "No RAG documents are available yet. Upload a text or Markdown document, then ask again.";
        }
        String sourceTitles = sources.stream().map(RagSourceResponse::title).distinct().collect(Collectors.joining(", "));
        return "The closest knowledge base sources for \"" + question + "\" are: " + sourceTitles + ".";
    }

    private RagDocumentResponse toDocumentResponse(RagDocument document) {
        return new RagDocumentResponse(
                document.getId(),
                document.getTitle(),
                document.getFileName(),
                document.getContentType(),
                document.getUploadedBy(),
                document.getChunkCount(),
                document.getCreatedAt()
        );
    }

    private RagSourceResponse toSourceResponse(ScoredChunk scored) {
        RagChunk chunk = scored.chunk();
        return new RagSourceResponse(
                chunk.getDocument().getId(),
                chunk.getDocument().getTitle(),
                chunk.getChunkIndex(),
                round(scored.score()),
                preview(chunk.getContent())
        );
    }

    private List<String> chunk(String content) {
        String normalized = content.replace("\r", " ").replaceAll("[ \\t]+", " ").trim();
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(start + CHUNK_SIZE, normalized.length());
            chunks.add(normalized.substring(start, end).trim());
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(0, end - CHUNK_OVERLAP);
        }
        return chunks;
    }

    private boolean isTextDocument(String fileName, String contentType) {
        String lower = fileName.toLowerCase(Locale.ROOT);
        return lower.endsWith(".txt")
                || lower.endsWith(".md")
                || "text/plain".equalsIgnoreCase(contentType)
                || "text/markdown".equalsIgnoreCase(contentType);
    }

    private String titleFrom(String fileName) {
        int dot = fileName.lastIndexOf('.');
        String title = dot > 0 ? fileName.substring(0, dot) : fileName;
        return title.replace('-', ' ').replace('_', ' ').trim();
    }

    private String preview(String content) {
        String compact = content.replaceAll("\\s+", " ").trim();
        return compact.length() <= 260 ? compact : compact.substring(0, 260) + "...";
    }

    private String serialize(float[] vector) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(vector[i]);
        }
        return builder.toString();
    }

    private float[] deserialize(String serialized) {
        String[] parts = serialized.split(",");
        float[] vector = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            vector[i] = Float.parseFloat(parts[i]);
        }
        return vector;
    }

    private double cosine(float[] left, float[] right) {
        double dot = 0;
        double leftNorm = 0;
        double rightNorm = 0;
        int length = Math.min(left.length, right.length);
        for (int i = 0; i < length; i++) {
            dot += left[i] * right[i];
            leftNorm += left[i] * left[i];
            rightNorm += right[i] * right[i];
        }
        if (leftNorm == 0 || rightNorm == 0) {
            return 0;
        }
        return dot / (Math.sqrt(leftNorm) * Math.sqrt(rightNorm));
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    private record Retrieval(boolean embeddingsUsed, List<ScoredChunk> chunks, List<RagSourceResponse> sources) {
    }

    private record ScoredChunk(RagChunk chunk, double score) {
    }
}
