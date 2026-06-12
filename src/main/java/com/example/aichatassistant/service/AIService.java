package com.example.aichatassistant.service;

import com.example.aichatassistant.entity.ChatMessage;
import com.example.aichatassistant.tool.BusinessTool;
import com.example.aichatassistant.tool.CalculatorTool;
import com.example.aichatassistant.tool.FileTool;
import com.example.aichatassistant.tool.WebRequestTool;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.output.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    private final ChatLanguageModel chatLanguageModel;
    private final CalculatorTool calculatorTool;
    private final FileTool fileTool;
    private final WebRequestTool webRequestTool;
    private final BusinessTool businessTool;

    public String generateResponse(List<ChatMessage> history, String userMessage) {
        log.info("Generating AI response");
        List<dev.langchain4j.data.message.ChatMessage> messages = new ArrayList<>();
        
        for (ChatMessage m : history) {
            if ("user".equals(m.getRole())) {
                messages.add(UserMessage.from(m.getContent()));
            } else {
                messages.add(AiMessage.from(m.getContent()));
            }
        }
        
        messages.add(UserMessage.from(userMessage));
        
        Response<AiMessage> response = chatLanguageModel.generate(messages);
        String result = response.content().text();
        log.info("AI response generated, length: {} characters", result.length());
        return result;
    }

    public String generateWithStructuredOutput(List<ChatMessage> history, String userMessage) {
        log.info("Generating structured AI response");
        List<dev.langchain4j.data.message.ChatMessage> messages = new ArrayList<>();
        messages.add(dev.langchain4j.data.message.SystemMessage.from("请以JSON格式输出结果，确保JSON格式正确。"));
        
        for (ChatMessage m : history) {
            if ("user".equals(m.getRole())) {
                messages.add(UserMessage.from(m.getContent()));
            } else {
                messages.add(AiMessage.from(m.getContent()));
            }
        }
        
        messages.add(UserMessage.from(userMessage));
        
        Response<AiMessage> response = chatLanguageModel.generate(messages);
        return response.content().text();
    }

    public String generateWithTools(List<ChatMessage> history, String userMessage) {
        log.info("Generating AI response with tools");
        
        String toolList = "可用工具：\n" +
                "1. calculator.calculate(expression) - 数学计算\n" +
                "2. calculator.add(a, b) - 加法\n" +
                "3. calculator.subtract(a, b) - 减法\n" +
                "4. calculator.multiply(a, b) - 乘法\n" +
                "5. calculator.divide(a, b) - 除法\n" +
                "6. fileTool.readFile(path) - 读取文件\n" +
                "7. fileTool.listFiles(dir) - 列出文件\n" +
                "8. webRequestTool.get(url) - HTTP GET请求\n" +
                "9. businessTool.getCurrentTime() - 获取当前时间\n" +
                "10. businessTool.generateRandomNumber(min, max) - 生成随机数\n";

        String prompt = "你现在可以使用工具来回答问题。如果需要使用工具，请按照以下格式输出工具调用：\n" +
                "工具调用格式：[工具名.方法名(参数)]\n\n" +
                "可用工具列表：\n" + toolList + "\n\n" +
                "问题：" + userMessage + "\n\n" +
                "请分析是否需要使用工具，如果需要，输出工具调用；如果不需要，可以直接回答。";

        Response<AiMessage> response = chatLanguageModel.generate(List.of(UserMessage.from(prompt)));
        String aiResponse = response.content().text();
        
        if (aiResponse.contains("[") && aiResponse.contains("]")) {
            String toolCall = aiResponse.substring(aiResponse.indexOf("[") + 1, aiResponse.indexOf("]"));
            String result = executeToolCall(toolCall);
            String finalPrompt = "工具执行结果：\n" + result + "\n\n请根据工具执行结果回答原始问题：" + userMessage;
            response = chatLanguageModel.generate(List.of(UserMessage.from(finalPrompt)));
            return response.content().text();
        }
        
        return aiResponse;
    }

    private String executeToolCall(String toolCall) {
        try {
            // 使用正则表达式解析工具调用，格式: [toolName.methodName(arg1, arg2, ...)]
            Pattern pattern = Pattern.compile("\\[(\\w+)\\.(\\w+)\\((.*)?\\)\\]");
            Matcher matcher = pattern.matcher(toolCall);
            
            if (!matcher.matches()) {
                log.warn("Invalid tool call format: {}", toolCall);
                return "无效的工具调用格式: " + toolCall;
            }
            
            String toolName = matcher.group(1);
            String methodName = matcher.group(2);
            String argsStr = matcher.group(3);
            
            // 解析参数
            String[] args = parseArguments(argsStr);
            
            log.info("Executing tool: {}.{} with args: {}", toolName, methodName, Arrays.toString(args));
            
            return switch (toolName.toLowerCase()) {
                case "calculator" -> executeCalculator(methodName, args);
                case "filetool" -> executeFileTool(methodName, args);
                case "webrequesttool" -> executeWebRequestTool(methodName, args);
                case "businesstool" -> executeBusinessTool(methodName, args);
                default -> "未知工具: " + toolName;
            };
        } catch (Exception e) {
            log.error("Error executing tool call: {}", e.getMessage(), e);
            return "工具执行错误: " + e.getMessage();
        }
    }
    
    private String[] parseArguments(String argsStr) {
        if (argsStr == null || argsStr.trim().isEmpty()) {
            return new String[0];
        }
        
        // 使用更智能的参数解析，支持引号和嵌套括号
        List<String> args = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        char quoteChar = 0;
        int depth = 0;
        
        for (int i = 0; i < argsStr.length(); i++) {
            char c = argsStr.charAt(i);
            
            if ((c == '"' || c == '\'') && (i == 0 || argsStr.charAt(i - 1) != '\\')) {
                if (!inQuotes) {
                    inQuotes = true;
                    quoteChar = c;
                } else if (c == quoteChar) {
                    inQuotes = false;
                }
                current.append(c);
            } else if (c == '(' && !inQuotes) {
                depth++;
                current.append(c);
            } else if (c == ')' && !inQuotes) {
                depth--;
                current.append(c);
            } else if (c == ',' && !inQuotes && depth == 0) {
                args.add(current.toString().trim());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        
        if (current.length() > 0) {
            args.add(current.toString().trim());
        }
        
        // 移除引号
        return args.stream()
                .map(arg -> {
                    String trimmed = arg.trim();
                    if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) ||
                        (trimmed.startsWith("'") && trimmed.endsWith("'"))) {
                        return trimmed.substring(1, trimmed.length() - 1);
                    }
                    return trimmed;
                })
                .toArray(String[]::new);
    }

    private String executeCalculator(String methodName, String[] args) {
        return switch (methodName.toLowerCase()) {
            case "calculate" -> calculatorTool.calculate(args[0]);
            case "add" -> calculatorTool.add(Double.parseDouble(args[0]), Double.parseDouble(args[1]));
            case "subtract" -> calculatorTool.subtract(Double.parseDouble(args[0]), Double.parseDouble(args[1]));
            case "multiply" -> calculatorTool.multiply(Double.parseDouble(args[0]), Double.parseDouble(args[1]));
            case "divide" -> calculatorTool.divide(Double.parseDouble(args[0]), Double.parseDouble(args[1]));
            default -> "未知方法: " + methodName;
        };
    }

    private String executeFileTool(String methodName, String[] args) {
        return switch (methodName.toLowerCase()) {
            case "readfile" -> fileTool.readFile(args[0]);
            case "listfiles" -> fileTool.listFiles(args.length > 0 ? args[0] : "");
            case "fileexists" -> fileTool.fileExists(args[0]);
            case "writefile" -> fileTool.writeFile(args[0], args[1]);
            default -> "未知方法: " + methodName;
        };
    }

    private String executeWebRequestTool(String methodName, String[] args) {
        return switch (methodName.toLowerCase()) {
            case "get" -> webRequestTool.get(args[0]);
            case "getstatuscode" -> webRequestTool.getStatusCode(args[0]);
            default -> "未知方法: " + methodName;
        };
    }

    private String executeBusinessTool(String methodName, String[] args) {
        return switch (methodName.toLowerCase()) {
            case "getcurrenttime" -> businessTool.getCurrentTime();
            case "generaterandomnumber" -> businessTool.generateRandomNumber(
                    Integer.parseInt(args[0]), Integer.parseInt(args[1]));
            case "reversestring" -> businessTool.reverseString(args[0]);
            case "touppercase" -> businessTool.toUpperCase(args[0]);
            case "tolowercase" -> businessTool.toLowerCase(args[0]);
            case "stringlength" -> businessTool.stringLength(args[0]);
            default -> "未知方法: " + methodName;
        };
    }
}