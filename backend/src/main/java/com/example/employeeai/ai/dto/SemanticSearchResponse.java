package com.example.employeeai.ai.dto;

import com.example.employeeai.employee.dto.EmployeeSearchResult;

import java.util.List;

public record SemanticSearchResponse(
        String query,
        boolean embeddingsUsed,
        List<EmployeeSearchResult> matches
) {
}
