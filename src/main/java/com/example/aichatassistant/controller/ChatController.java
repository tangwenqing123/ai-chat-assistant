package com.example.aichatassistant.controller;

import com.example.aichatassistant.dto.ChatRequest;
import com.example.aichatassistant.dto.ChatResponse;
import com.example.aichatassistant.dto.ConversationSummary;
import com.example.aichatassistant.entity.ChatMessage;
import com.example.aichatassistant.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        log.info("POST /api/chat - message: {}", request.getMessage());
        ChatResponse response = chatService.chat(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history/{chatId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable String chatId) {
        log.info("GET /api/chat/history/{}", chatId);
        List<ChatMessage> history = chatService.getChatHistory(chatId);
        return ResponseEntity.ok(history);
    }

    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> deleteChat(@PathVariable String chatId) {
        log.info("DELETE /api/chat/{}", chatId);
        chatService.deleteChat(chatId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<ConversationSummary>> listConversations() {
        log.info("GET /api/chat/conversations");
        List<ConversationSummary> conversations = chatService.listConversations();
        return ResponseEntity.ok(conversations);
    }
}