package com.example.employeeai.ai.dto;

import com.example.employeeai.employee.dto.EmployeeSearchResult;

import java.util.List;

public record AiChatResponse(
        String answer,
        List<EmployeeSearchResult> retrievedEmployees
) {
}
