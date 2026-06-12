package com.example.aichatassistant.controller;

import com.example.aichatassistant.entity.ChatMessage;
import com.example.aichatassistant.service.MemoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/memory")
@RequiredArgsConstructor
public class MemoryController {

    private final MemoryService memoryService;

    @GetMapping("/{chatId}")
    public ResponseEntity<List<ChatMessage>> getMemory(@PathVariable String chatId) {
        log.info("GET /api/memory/{}", chatId);
        List<ChatMessage> messages = memoryService.loadConversation(chatId);
        return ResponseEntity.ok(messages);
    }

    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> clearMemory(@PathVariable String chatId) {
        log.info("DELETE /api/memory/{}", chatId);
        memoryService.deleteConversation(chatId);
        return ResponseEntity.noContent().build();
    }
}