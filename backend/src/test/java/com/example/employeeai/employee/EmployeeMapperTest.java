package com.example.employeeai.employee;

import com.example.employeeai.employee.dto.EmployeeRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class EmployeeMapperTest {

    private final EmployeeMapper mapper = new EmployeeMapper();

    @Test
    void mapsEmployeeRequestToResponseShape() {
        Employee employee = new Employee();
        mapper.updateEntity(employee, new EmployeeRequest(
                "EMP-1",
                "Aarav",
                "Sharma",
                "AARAV.SHARMA@EXAMPLE.COM",
                "9999999999",
                "Engineering",
                "Backend Developer",
                "Priya",
                "Bengaluru",
                EmploymentType.FULL_TIME,
                EmployeeStatus.ACTIVE,
                LocalDate.of(2025, 1, 10),
                new BigDecimal("1200000"),
                "Java and Spring Boot developer",
                Set.of("Java", "Spring Boot", "MySQL")
        ));

        var response = mapper.toResponse(employee);

        assertThat(response.fullName()).isEqualTo("Aarav Sharma");
        assertThat(response.email()).isEqualTo("aarav.sharma@example.com");
        assertThat(response.skills()).contains("Java", "Spring Boot", "MySQL");
    }
}
