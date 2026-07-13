package com.example.employeeai.mcp.dto;

import java.util.Map;

public record McpToolResponse(
        String name,
        String description,
        Map<String, Object> inputSchema
) {
}
