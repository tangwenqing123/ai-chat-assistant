package com.example.aichatassistant.service;

import com.example.aichatassistant.dto.ChatRequest;
import com.example.aichatassistant.dto.ChatResponse;
import com.example.aichatassistant.dto.ConversationSummary;
import com.example.aichatassistant.entity.ChatMessage;
import com.example.aichatassistant.entity.Conversation;
import com.example.aichatassistant.exception.NotFoundException;
import com.example.aichatassistant.repository.ChatMessageRepository;
import com.example.aichatassistant.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final AIService aiService;
    private final MemoryService memoryService;
    private final ConversationRepository conversationRepository;
    private final ChatMessageRepository chatMessageRepository;

    @Transactional
    public ChatResponse chat(ChatRequest request) {
        log.info("Processing chat request, chatId: {}, message: {}", 
                request.getChatId(), request.getMessage());

        String chatId = request.getChatId();
        if (chatId == null || chatId.isEmpty()) {
            chatId = memoryService.createConversation();
        } else if (!memoryService.conversationExists(chatId)) {
            memoryService.createConversation(chatId);
        }

        memoryService.saveMessage(chatId, "user", request.getMessage());

        List<ChatMessage> history = memoryService.loadConversation(chatId);

        String response;
        boolean toolUsed = false;

        if (Boolean.TRUE.equals(request.getToolEnabled())) {
            response = aiService.generateWithTools(history, request.getMessage());
            toolUsed = true;
        } else if (Boolean.TRUE.equals(request.getStructuredOutput())) {
            response = aiService.generateWithStructuredOutput(history, request.getMessage());
        } else {
            response = aiService.generateResponse(history, request.getMessage());
        }

        ChatMessage aiMessage = memoryService.saveMessage(chatId, "assistant", response);

        return ChatResponse.builder()
                .chatId(chatId)
                .messageId(aiMessage.getId())
                .response(response)
                .timestamp(LocalDateTime.now())
                .sources(new ArrayList<>())
                .toolUsed(toolUsed)
                .build();
    }

    public List<ChatMessage> getChatHistory(String chatId) {
        log.info("Getting chat history for: {}", chatId);
        if (!memoryService.conversationExists(chatId)) {
            throw new NotFoundException("对话不存在: " + chatId);
        }
        return memoryService.loadConversation(chatId);
    }

    @Transactional
    public void deleteChat(String chatId) {
        log.info("Deleting chat: {}", chatId);
        memoryService.deleteConversation(chatId);
    }

    public List<ConversationSummary> listConversations() {
        log.info("Listing all conversations");
        List<Conversation> conversations = conversationRepository.findAllByOrderByUpdatedAtDesc();
        
        return conversations.stream()
                .map(c -> {
                    Long count = chatMessageRepository.countByConversationId(c.getId());
                    return ConversationSummary.builder()
                            .id(c.getId())
                            .title(c.getTitle())
                            .createdAt(c.getCreatedAt())
                            .updatedAt(c.getUpdatedAt())
                            .messageCount(count.intValue())
                            .build();
                })
                .collect(Collectors.toList());
    }
}