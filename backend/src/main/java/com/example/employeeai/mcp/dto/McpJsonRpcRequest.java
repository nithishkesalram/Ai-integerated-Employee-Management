package com.example.employeeai.mcp.dto;

import java.util.Map;

public record McpJsonRpcRequest(
        String jsonrpc,
        String id,
        String method,
        Map<String, Object> params
) {
}
