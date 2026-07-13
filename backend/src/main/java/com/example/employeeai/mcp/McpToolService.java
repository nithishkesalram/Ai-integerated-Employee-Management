package com.example.employeeai.mcp;

import com.example.employeeai.ai.AiService;
import com.example.employeeai.exception.ApiException;
import com.example.employeeai.mcp.dto.McpJsonRpcRequest;
import com.example.employeeai.mcp.dto.McpJsonRpcResponse;
import com.example.employeeai.mcp.dto.McpToolResponse;
import com.example.employeeai.order.OrderService;
import com.example.employeeai.product.ProductService;
import com.example.employeeai.rag.RagService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class McpToolService {

    private final AiService aiService;
    private final ProductService productService;
    private final OrderService orderService;
    private final RagService ragService;

    public McpToolService(AiService aiService,
                          ProductService productService,
                          OrderService orderService,
                          RagService ragService) {
        this.aiService = aiService;
        this.productService = productService;
        this.orderService = orderService;
        this.ragService = ragService;
    }

    public List<McpToolResponse> listTools() {
        return List.of(
                new McpToolResponse(
                        "employee.search",
                        "Find employees by natural-language skill, role, department, or summary.",
                        schema(Map.of(
                                "query", Map.of("type", "string"),
                                "limit", Map.of("type", "integer", "default", 5)
                        ), List.of("query"))
                ),
                new McpToolResponse(
                        "product.catalog",
                        "Return the active product catalog, using the cached product list when cache is enabled.",
                        schema(Map.of(), List.of())
                ),
                new McpToolResponse(
                        "order.metrics",
                        "Return order and payment metrics for dashboards or AI tools.",
                        schema(Map.of(), List.of())
                ),
                new McpToolResponse(
                        "rag.ask",
                        "Ask the uploaded RAG knowledge base a question and return answer plus sources.",
                        schema(Map.of(
                                "question", Map.of("type", "string"),
                                "limit", Map.of("type", "integer", "default", 5)
                        ), List.of("question"))
                )
        );
    }

    public Object callTool(String toolName, Map<String, Object> arguments) {
        Map<String, Object> safeArguments = arguments == null ? Map.of() : arguments;
        return switch (toolName) {
            case "employee.search" -> aiService.semanticSearch(requiredString(safeArguments, "query"), integer(safeArguments, "limit", 5));
            case "product.catalog" -> productService.catalog();
            case "order.metrics" -> orderService.metrics();
            case "rag.ask" -> ragService.chat(requiredString(safeArguments, "question"), integer(safeArguments, "limit", 5));
            default -> throw new ApiException(HttpStatus.NOT_FOUND, "MCP tool not found: " + toolName);
        };
    }

    public McpJsonRpcResponse handleJsonRpc(McpJsonRpcRequest request) {
        try {
            Object result = switch (request.method()) {
                case "initialize" -> Map.of(
                        "serverInfo", Map.of("name", "employee-ai-mcp", "version", "1.0.0"),
                        "capabilities", Map.of("tools", Map.of())
                );
                case "tools/list" -> Map.of("tools", listTools());
                case "tools/call" -> Map.of("content", List.of(Map.of(
                        "type", "json",
                        "json", callTool(requiredString(params(request), "name"), mapArgument(params(request), "arguments"))
                )));
                default -> throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported MCP method: " + request.method());
            };
            return new McpJsonRpcResponse("2.0", request.id(), result, null);
        } catch (RuntimeException exception) {
            return new McpJsonRpcResponse("2.0", request.id(), null,
                    new McpJsonRpcResponse.McpError(-32000, exception.getMessage()));
        }
    }

    private Map<String, Object> schema(Map<String, Object> properties, List<String> required) {
        return Map.of(
                "type", "object",
                "properties", properties,
                "required", required
        );
    }

    private Map<String, Object> params(McpJsonRpcRequest request) {
        return request.params() == null ? Map.of() : request.params();
    }

    private String requiredString(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (value == null || value.toString().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required argument: " + name);
        }
        return value.toString();
    }

    private int integer(Map<String, Object> arguments, String name, int fallback) {
        Object value = arguments.get(name);
        if (value == null) {
            return fallback;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(value.toString());
    }

    private Map<String, Object> mapArgument(Map<String, Object> arguments, String name) {
        Object value = arguments.get(name);
        if (!(value instanceof Map<?, ?> rawMap)) {
            return Map.of();
        }
        Map<String, Object> converted = new LinkedHashMap<>();
        rawMap.forEach((key, mapValue) -> converted.put(String.valueOf(key), mapValue));
        return converted;
    }
}
