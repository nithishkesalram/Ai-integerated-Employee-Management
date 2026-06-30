package com.example.employeeai.dashboard.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummary(
        long totalEmployees,
        long activeEmployees,
        long onLeaveEmployees,
        long inactiveEmployees,
        Map<String, Long> departmentCounts,
        Map<String, Long> statusCounts,
        List<SkillCount> topSkills,
        String aiInsights
) {
    public record SkillCount(String skill, long count) {
    }
}
