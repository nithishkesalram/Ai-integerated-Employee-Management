package com.example.employeeai.employee.dto;

import com.example.employeeai.employee.EmployeeStatus;
import com.example.employeeai.employee.EmploymentType;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

public record EmployeeResponse(
        Long id,
        String employeeCode,
        String firstName,
        String lastName,
        String fullName,
        String email,
        String phone,
        String department,
        String jobTitle,
        String managerName,
        String location,
        EmploymentType employmentType,
        EmployeeStatus status,
        LocalDate dateOfJoining,
        BigDecimal salary,
        String summary,
        String profilePictureUrl,
        Set<String> skills,
        Instant createdAt,
        Instant updatedAt
) {
}
