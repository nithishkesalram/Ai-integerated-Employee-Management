package com.example.employeeai.ai;

import com.example.employeeai.ai.dto.AiChatRequest;
import com.example.employeeai.ai.dto.AiChatResponse;
import com.example.employeeai.ai.dto.EmailGenerationRequest;
import com.example.employeeai.ai.dto.EmailGenerationResponse;
import com.example.employeeai.ai.dto.PerformanceReviewRequest;
import com.example.employeeai.ai.dto.PerformanceReviewResponse;
import com.example.employeeai.ai.dto.SemanticSearchRequest;
import com.example.employeeai.ai.dto.SemanticSearchResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;

    public AiController(AiService aiService) {
        this.aiService = aiService;
    }

    @PostMapping("/chat")
    public AiChatResponse chat(@Valid @RequestBody AiChatRequest request) {
        return aiService.chat(request.question());
    }

    @PostMapping("/semantic-search")
    public SemanticSearchResponse semanticSearch(@Valid @RequestBody SemanticSearchRequest request) {
        return aiService.semanticSearch(request.query(), request.limit());
    }

    @PostMapping("/performance-review")
    public PerformanceReviewResponse performanceReview(@Valid @RequestBody PerformanceReviewRequest request) {
        return aiService.generatePerformanceReview(request);
    }

    @PostMapping("/email")
    public EmailGenerationResponse email(@Valid @RequestBody EmailGenerationRequest request) {
        return aiService.generateEmail(request);
    }
}
