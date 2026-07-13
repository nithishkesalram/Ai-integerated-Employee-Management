package com.example.employeeai.mcp;

import com.example.employeeai.mcp.dto.McpJsonRpcRequest;
import com.example.employeeai.mcp.dto.McpJsonRpcResponse;
import com.example.employeeai.mcp.dto.McpToolCallRequest;
import com.example.employeeai.mcp.dto.McpToolCallResponse;
import com.example.employeeai.mcp.dto.McpToolResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/mcp")
public class McpController {

    private final McpToolService mcpToolService;

    public McpController(McpToolService mcpToolService) {
        this.mcpToolService = mcpToolService;
    }

    @GetMapping("/tools")
    public List<McpToolResponse> tools() {
        return mcpToolService.listTools();
    }

    @PostMapping("/tools/{toolName}/call")
    public McpToolCallResponse callTool(@PathVariable String toolName, @RequestBody McpToolCallRequest request) {
        return new McpToolCallResponse(toolName, mcpToolService.callTool(toolName, request.arguments()));
    }

    @PostMapping
    public McpJsonRpcResponse jsonRpc(@RequestBody McpJsonRpcRequest request) {
        return mcpToolService.handleJsonRpc(request);
    }
}
