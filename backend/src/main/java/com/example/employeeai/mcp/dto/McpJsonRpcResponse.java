package com.example.employeeai.mcp.dto;

public record McpJsonRpcResponse(
        String jsonrpc,
        String id,
        Object result,
        McpError error
) {

    public record McpError(int code, String message) {
    }
}
