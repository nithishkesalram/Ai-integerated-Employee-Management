package com.example.employeeai.employee;

import com.example.employeeai.employee.dto.EmployeeRequest;
import com.example.employeeai.employee.dto.EmployeeResponse;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getEmployeeCode(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getFullName(),
                employee.getEmail(),
                employee.getPhone(),
                employee.getDepartment(),
                employee.getJobTitle(),
                employee.getManagerName(),
                employee.getLocation(),
                employee.getEmploymentType(),
                employee.getStatus(),
                employee.getDateOfJoining(),
                employee.getSalary(),
                employee.getSummary(),
                employee.getProfilePictureUrl(),
                new LinkedHashSet<>(employee.getSkills()),
                employee.getCreatedAt(),
                employee.getUpdatedAt()
        );
    }

    public void updateEntity(Employee employee, EmployeeRequest request) {
        employee.setEmployeeCode(request.employeeCode().trim());
        employee.setFirstName(request.firstName().trim());
        employee.setLastName(request.lastName().trim());
        employee.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        employee.setPhone(blankToNull(request.phone()));
        employee.setDepartment(blankToNull(request.department()));
        employee.setJobTitle(blankToNull(request.jobTitle()));
        employee.setManagerName(blankToNull(request.managerName()));
        employee.setLocation(blankToNull(request.location()));
        employee.setEmploymentType(request.employmentType() == null ? EmploymentType.FULL_TIME : request.employmentType());
        employee.setStatus(request.status() == null ? EmployeeStatus.ACTIVE : request.status());
        employee.setDateOfJoining(request.dateOfJoining());
        employee.setSalary(request.salary());
        employee.setSummary(blankToNull(request.summary()));
        employee.setSkills(normalizeSkills(request.skills()));
        employee.touch();
    }

    private Set<String> normalizeSkills(Set<String> skills) {
        if (skills == null) {
            return new LinkedHashSet<>();
        }
        return skills.stream()
                .map(this::blankToNull)
                .filter(skill -> skill != null && !skill.isBlank())
                .map(String::trim)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private String blankToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
