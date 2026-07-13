package com.example.employeeai.rag;

import com.example.employeeai.rag.dto.RagChatRequest;
import com.example.employeeai.rag.dto.RagChatResponse;
import com.example.employeeai.rag.dto.RagDocumentResponse;
import com.example.employeeai.rag.dto.RagSearchResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    @GetMapping("/documents")
    public List<RagDocumentResponse> documents() {
        return ragService.listDocuments();
    }

    @PostMapping("/documents")
    @ResponseStatus(HttpStatus.CREATED)
    public RagDocumentResponse upload(@RequestParam("file") MultipartFile file, Authentication authentication) {
        return ragService.upload(file, authentication.getName());
    }

    @DeleteMapping("/documents/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        ragService.deleteDocument(id);
    }

    @PostMapping("/chat")
    public RagChatResponse chat(@Valid @RequestBody RagChatRequest request) {
        return ragService.chat(request.question(), request.limit());
    }

    @PostMapping("/search")
    public RagSearchResponse search(@Valid @RequestBody RagChatRequest request) {
        return ragService.search(request.question(), request.limit());
    }
}
