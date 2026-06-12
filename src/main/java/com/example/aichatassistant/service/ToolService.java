package com.example.aichatassistant.service;

import com.example.aichatassistant.dto.ToolResult;
import com.example.aichatassistant.tool.BusinessTool;
import com.example.aichatassistant.tool.CalculatorTool;
import com.example.aichatassistant.tool.FileTool;
import com.example.aichatassistant.tool.WebRequestTool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class ToolService {

    private final CalculatorTool calculatorTool;
    private final FileTool fileTool;
    private final WebRequestTool webRequestTool;
    private final BusinessTool businessTool;

    private final Map<String, ToolInfo> toolRegistry = new ConcurrentHashMap<>();

    public record ToolInfo(String name, String description, Class<?> toolClass, Method method) {}

    public ToolResult executeTool(String toolName, Object... args) {
        log.info("Executing tool: {} with args: {}", toolName, args);
        
        try {
            Object result;
            switch (toolName.toLowerCase()) {
                case "calculate":
                case "add":
                case "subtract":
                case "multiply":
                case "divide":
                case "square":
                case "sqrt":
                    result = invokeMethod(calculatorTool, toolName, args);
                    break;
                case "readfile":
                case "writefile":
                case "listfiles":
                case "fileexists":
                    result = invokeMethod(fileTool, toolName, args);
                    break;
                case "get":
                case "getstatuscode":
                    result = invokeMethod(webRequestTool, toolName, args);
                    break;
                case "getcurrenttime":
                case "generaterandomnumber":
                case "reversestring":
                case "touppercase":
                case "tolowercase":
                case "stringlength":
                    result = invokeMethod(businessTool, toolName, args);
                    break;
                default:
                    return ToolResult.builder()
                            .toolName(toolName)
                            .success(false)
                            .errorMessage("未知工具: " + toolName)
                            .build();
            }

            return ToolResult.builder()
                    .toolName(toolName)
                    .result(result != null ? result.toString() : "")
                    .success(true)
                    .build();
        } catch (Exception e) {
            log.error("Error executing tool: {}", e.getMessage());
            return ToolResult.builder()
                    .toolName(toolName)
                    .success(false)
                    .errorMessage(e.getMessage())
                    .build();
        }
    }

    public List<String> listTools() {
        List<String> tools = new ArrayList<>();
        tools.add("Calculator: calculate, add, subtract, multiply, divide, square, sqrt");
        tools.add("File: readFile, writeFile, listFiles, fileExists");
        tools.add("Web: get, getStatusCode");
        tools.add("Business: getCurrentTime, generateRandomNumber, reverseString, toUpperCase, toLowerCase, stringLength");
        return tools;
    }

    private Object invokeMethod(Object target, String methodName, Object... args) throws Exception {
        String camelCaseName = toCamelCase(methodName);
        Method[] methods = target.getClass().getMethods();
        
        for (Method method : methods) {
            if (method.getName().equalsIgnoreCase(camelCaseName)) {
                return method.invoke(target, args);
            }
        }
        
        throw new IllegalArgumentException("方法不存在: " + methodName);
    }

    private String toCamelCase(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        String[] parts = s.split("(?=[A-Z])|(?<=\\d)(?=\\D)");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String part = parts[i].toLowerCase();
            if (i == 0) {
                sb.append(part);
            } else {
                sb.append(Character.toUpperCase(part.charAt(0)));
                sb.append(part.substring(1));
            }
        }
        return sb.toString();
    }
}