package com.example.aichatassistant.controller;

import com.example.aichatassistant.dto.ToolResult;
import com.example.aichatassistant.service.ToolService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/tools")
@RequiredArgsConstructor
public class ToolController {

    private final ToolService toolService;

    @GetMapping
    public ResponseEntity<List<String>> listTools() {
        log.info("GET /api/tools");
        List<String> tools = toolService.listTools();
        return ResponseEntity.ok(tools);
    }

    @PostMapping("/{toolName}")
    public ResponseEntity<ToolResult> executeTool(@PathVariable String toolName, 
                                                  @RequestBody(required = false) Map<String, Object> params) {
        log.info("POST /api/tools/{}", toolName);
        
        Object[] args = new Object[0];
        if (params != null && params.containsKey("args")) {
            Object argsObj = params.get("args");
            if (argsObj instanceof List) {
                List<?> argsList = (List<?>) argsObj;
                args = argsList.toArray();
            }
        }
        
        ToolResult result = toolService.executeTool(toolName, args);
        return ResponseEntity.ok(result);
    }
}