package com.example.employeeai.ai;

import com.example.employeeai.ai.dto.AiChatResponse;
import com.example.employeeai.ai.dto.EmailGenerationRequest;
import com.example.employeeai.ai.dto.EmailGenerationResponse;
import com.example.employeeai.ai.dto.PerformanceReviewRequest;
import com.example.employeeai.ai.dto.PerformanceReviewResponse;
import com.example.employeeai.ai.dto.SemanticSearchResponse;
import com.example.employeeai.employee.Employee;
import com.example.employeeai.employee.EmployeeMapper;
import com.example.employeeai.employee.EmployeeRepository;
import com.example.employeeai.employee.dto.EmployeeSearchResult;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AiService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeMapper employeeMapper;
    private final ChatClient chatClient;
    private final EmbeddingModel embeddingModel;

    public AiService(EmployeeRepository employeeRepository,
                     EmployeeMapper employeeMapper,
                     ObjectProvider<ChatClient.Builder> chatClientBuilderProvider,
                     ObjectProvider<EmbeddingModel> embeddingModelProvider) {
        this.employeeRepository = employeeRepository;
        this.employeeMapper = employeeMapper;
        ChatClient.Builder builder = chatClientBuilderProvider.getIfAvailable();
        this.chatClient = builder == null ? null : builder
                .defaultSystem("You are an HR assistant. Use the provided employee context, be concise, and avoid inventing employee facts.")
                .build();
        this.embeddingModel = embeddingModelProvider.getIfAvailable();
    }

    public AiChatResponse chat(String question) {
        SemanticSearchResponse search = semanticSearch(question, 5);
        String context = search.matches().stream()
                .map(result -> employeeDocument(employeeRepository.findById(result.employee().id()).orElseThrow()))
                .collect(Collectors.joining("\n---\n"));
        String prompt = """
                Employee context:
                %s

                User question:
                %s

                Answer with practical HR wording. If the data is insufficient, say what is missing.
                """.formatted(context, question);
        String answer = callAi(prompt, fallbackAnswer(question, search.matches()));
        return new AiChatResponse(answer, search.matches());
    }

    public SemanticSearchResponse semanticSearch(String query, Integer requestedLimit) {
        int limit = requestedLimit == null ? 5 : requestedLimit;
        List<Employee> employees = employeeRepository.findAll();
        boolean embeddingsUsed = embeddingModel != null;
        List<ScoredEmployee> scored;
        if (embeddingsUsed) {
            try {
                scored = scoreWithEmbeddings(query, employees);
            } catch (RuntimeException exception) {
                embeddingsUsed = false;
                scored = scoreLexically(query, employees);
            }
        } else {
            scored = scoreLexically(query, employees);
        }

        List<EmployeeSearchResult> matches = scored.stream()
                .sorted(Comparator.comparingDouble(ScoredEmployee::score).reversed())
                .limit(limit)
                .map(scoredEmployee -> new EmployeeSearchResult(
                        employeeMapper.toResponse(scoredEmployee.employee()),
                        round(scoredEmployee.score()),
                        scoredEmployee.reason()
                ))
                .toList();
        return new SemanticSearchResponse(query, embeddingsUsed, matches);
    }

    public PerformanceReviewResponse generatePerformanceReview(PerformanceReviewRequest request) {
        Employee employee = employeeRepository.findById(request.employeeId()).orElseThrow();
        String prompt = """
                Write a professional performance review.

                Employee:
                %s

                Review period: %s
                Achievements: %s
                Improvement areas: %s
                Goals: %s

                Format with these headings: Summary, Strengths, Development Areas, Next Goals, Manager Notes.
                """.formatted(
                employeeDocument(employee),
                valueOrDefault(request.reviewPeriod(), "Current cycle"),
                request.achievements(),
                valueOrDefault(request.improvementAreas(), "Not specified"),
                valueOrDefault(request.goals(), "Not specified")
        );
        String fallback = """
                Summary
                %s delivered meaningful contributions during %s.

                Strengths
                %s

                Development Areas
                %s

                Next Goals
                %s

                Manager Notes
                Continue tracking measurable outcomes and align growth goals with team priorities.
                """.formatted(
                employee.getFullName(),
                valueOrDefault(request.reviewPeriod(), "the current cycle"),
                request.achievements(),
                valueOrDefault(request.improvementAreas(), "No major improvement area was provided."),
                valueOrDefault(request.goals(), "Define clear goals for the next review cycle.")
        );
        return new PerformanceReviewResponse(employee.getId(), employee.getFullName(), callAi(prompt, fallback));
    }

    public EmailGenerationResponse generateEmail(EmailGenerationRequest request) {
        String prompt = """
                Create an HR email.

                Purpose: %s
                Recipient: %s
                Tone: %s
                Context: %s

                Return only:
                Subject: ...

                Body:
                ...
                """.formatted(
                request.purpose(),
                valueOrDefault(request.recipientName(), "Employee"),
                valueOrDefault(request.tone(), "professional"),
                request.context()
        );
        String generated = callAi(prompt, fallbackEmail(request));
        String subject = "HR Update: " + request.purpose();
        String body = generated;
        int bodyIndex = generated.toLowerCase(Locale.ROOT).indexOf("body:");
        if (generated.toLowerCase(Locale.ROOT).startsWith("subject:") && bodyIndex > -1) {
            subject = generated.substring("subject:".length(), bodyIndex).trim();
            body = generated.substring(bodyIndex + "body:".length()).trim();
        }
        return new EmailGenerationResponse(subject, body);
    }

    public String dashboardInsights(List<Employee> employees) {
        String context = employees.stream().limit(25).map(this::employeeDocument).collect(Collectors.joining("\n"));
        String fallback = "Focus hiring and upskilling around the most common department needs, monitor inactive/on-leave counts, and review teams with single-skill concentration.";
        String prompt = """
                Give 3 concise HR analytics insights from this employee data. Mention risks and opportunities.

                %s
                """.formatted(context);
        return callAi(prompt, fallback);
    }

    private List<ScoredEmployee> scoreWithEmbeddings(String query, List<Employee> employees) {
        float[] queryVector = embeddingModel.embed(query);
        List<ScoredEmployee> results = new ArrayList<>();
        for (Employee employee : employees) {
            float[] employeeVector = embeddingModel.embed(employeeDocument(employee));
            double score = cosine(queryVector, employeeVector);
            results.add(new ScoredEmployee(employee, score, "Embedding similarity across skills, role, department, and summary."));
        }
        return results;
    }

    private List<ScoredEmployee> scoreLexically(String query, List<Employee> employees) {
        Set<String> tokens = tokens(query);
        return employees.stream()
                .map(employee -> {
                    String document = employeeDocument(employee).toLowerCase(Locale.ROOT);
                    long hits = tokens.stream().filter(document::contains).count();
                    double score = tokens.isEmpty() ? 0 : (double) hits / tokens.size();
                    String reason = hits > 0 ? "Matched " + hits + " query terms in employee profile." : "Low lexical match.";
                    return new ScoredEmployee(employee, score, reason);
                })
                .toList();
    }

    private Set<String> tokens(String query) {
        return Arrays.stream(query.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+"))
                .filter(token -> token.length() > 1)
                .collect(Collectors.toCollection(LinkedHashSet::new));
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

    private String callAi(String prompt, String fallback) {
        if (chatClient == null) {
            return fallback;
        }
        try {
            String content = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
            return content == null || content.isBlank() ? fallback : content.trim();
        } catch (RuntimeException exception) {
            return fallback;
        }
    }

    private String employeeDocument(Employee employee) {
        return """
                Name: %s
                Employee code: %s
                Department: %s
                Role: %s
                Manager: %s
                Location: %s
                Status: %s
                Skills: %s
                Summary: %s
                """.formatted(
                employee.getFullName(),
                employee.getEmployeeCode(),
                valueOrDefault(employee.getDepartment(), "Unknown"),
                valueOrDefault(employee.getJobTitle(), "Unknown"),
                valueOrDefault(employee.getManagerName(), "Unknown"),
                valueOrDefault(employee.getLocation(), "Unknown"),
                employee.getStatus(),
                String.join(", ", employee.getSkills()),
                valueOrDefault(employee.getSummary(), "No summary")
        );
    }

    private String fallbackAnswer(String question, List<EmployeeSearchResult> matches) {
        String names = matches.stream().map(match -> match.employee().fullName()).collect(Collectors.joining(", "));
        return "Based on the current employee data, the closest matches for \"" + question + "\" are: " + names + ".";
    }

    private String fallbackEmail(EmailGenerationRequest request) {
        String greeting = request.recipientName() == null || request.recipientName().isBlank()
                ? "Hello,"
                : "Hello " + request.recipientName().trim() + ",";
        return """
                Subject: HR Update: %s

                Body:
                %s

                %s

                Regards,
                HR Team
                """.formatted(request.purpose(), greeting, request.context());
    }

    private String valueOrDefault(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private double round(double value) {
        return Math.round(value * 1000.0) / 1000.0;
    }

    private record ScoredEmployee(Employee employee, double score, String reason) {
    }
}
