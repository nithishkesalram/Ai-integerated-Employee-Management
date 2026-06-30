package com.example.employeeai.dashboard;

import com.example.employeeai.ai.AiService;
import com.example.employeeai.dashboard.dto.DashboardSummary;
import com.example.employeeai.employee.Employee;
import com.example.employeeai.employee.EmployeeRepository;
import com.example.employeeai.employee.EmployeeStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final EmployeeRepository employeeRepository;
    private final AiService aiService;

    public DashboardService(EmployeeRepository employeeRepository, AiService aiService) {
        this.employeeRepository = employeeRepository;
        this.aiService = aiService;
    }

    public DashboardSummary summary() {
        List<Employee> employees = employeeRepository.findAll();
        Map<String, Long> statusCounts = employeeRepository.countByStatus().stream()
                .collect(Collectors.toMap(row -> String.valueOf(row[0]), row -> (Long) row[1],
                        (first, second) -> first, LinkedHashMap::new));
        Map<String, Long> departmentCounts = employeeRepository.countByDepartment().stream()
                .collect(Collectors.toMap(row -> row[0] == null ? "Unassigned" : String.valueOf(row[0]), row -> (Long) row[1],
                        (first, second) -> first, LinkedHashMap::new));
        List<DashboardSummary.SkillCount> topSkills = employeeRepository.topSkills(PageRequest.of(0, 8)).stream()
                .map(row -> new DashboardSummary.SkillCount(String.valueOf(row[0]), (Long) row[1]))
                .toList();

        return new DashboardSummary(
                employees.size(),
                countStatus(statusCounts, EmployeeStatus.ACTIVE),
                countStatus(statusCounts, EmployeeStatus.ON_LEAVE),
                countStatus(statusCounts, EmployeeStatus.INACTIVE),
                departmentCounts,
                statusCounts,
                topSkills,
                aiService.dashboardInsights(employees)
        );
    }

    private long countStatus(Map<String, Long> statusCounts, EmployeeStatus status) {
        return statusCounts.getOrDefault(status.name(), 0L);
    }
}
