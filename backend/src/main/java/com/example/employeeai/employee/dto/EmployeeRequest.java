package com.example.employeeai.employee.dto;

import com.example.employeeai.employee.EmployeeStatus;
import com.example.employeeai.employee.EmploymentType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record EmployeeRequest(
        @NotBlank @Size(max = 40) String employeeCode,
        @NotBlank @Size(max = 80) String firstName,
        @NotBlank @Size(max = 80) String lastName,
        @NotBlank @Email @Size(max = 160) String email,
        @Size(max = 30) String phone,
        @Size(max = 80) String department,
        @Size(max = 120) String jobTitle,
        @Size(max = 120) String managerName,
        @Size(max = 120) String location,
        EmploymentType employmentType,
        EmployeeStatus status,
        LocalDate dateOfJoining,
        @PositiveOrZero BigDecimal salary,
        @Size(max = 2000) String summary,
        Set<@Size(max = 60) String> skills
) {
}
