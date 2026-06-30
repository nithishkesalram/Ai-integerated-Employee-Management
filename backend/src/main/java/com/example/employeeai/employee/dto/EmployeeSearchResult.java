package com.example.employeeai.employee.dto;

public record EmployeeSearchResult(
        EmployeeResponse employee,
        double score,
        String reason
) {
}
