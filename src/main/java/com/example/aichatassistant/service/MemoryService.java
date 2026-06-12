package com.example.aichatassistant.service;

import com.example.aichatassistant.entity.ChatMessage;
import com.example.aichatassistant.entity.Conversation;
import com.example.aichatassistant.exception.NotFoundException;
import com.example.aichatassistant.repository.ChatMessageRepository;
import com.example.aichatassistant.repository.ConversationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class MemoryService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;

    public List<ChatMessage> loadConversation(String chatId) {
        log.info("Loading conversation: {}", chatId);
        if (!conversationRepository.existsById(chatId)) {
            throw new NotFoundException("对话不存在: " + chatId);
        }
        return chatMessageRepository.findByConversationIdOrderByCreatedAtAsc(chatId);
    }

    @Transactional
    public ChatMessage saveMessage(String chatId, String role, String content) {
        log.info("Saving message to conversation: {}", chatId);
        
        if (!conversationRepository.existsById(chatId)) {
            createConversation(chatId);
        }

        ChatMessage message = ChatMessage.builder()
                .id(UUID.randomUUID().toString())
                .conversationId(chatId)
                .role(role)
                .content(content)
                .isToolCall(false)
                .build();
        
        return chatMessageRepository.save(message);
    }

    @Transactional
    public ChatMessage saveToolMessage(String chatId, String role, String content, String toolName) {
        log.info("Saving tool message to conversation: {}", chatId);
        
        ChatMessage message = ChatMessage.builder()
                .id(UUID.randomUUID().toString())
                .conversationId(chatId)
                .role(role)
                .content(content)
                .isToolCall(true)
                .toolName(toolName)
                .build();
        
        return chatMessageRepository.save(message);
    }

    @Transactional
    public String createConversation() {
        String chatId = UUID.randomUUID().toString();
        Conversation conversation = Conversation.builder()
                .id(chatId)
                .title("新对话")
                .build();
        conversationRepository.save(conversation);
        log.info("Created new conversation: {}", chatId);
        return chatId;
    }

    public void createConversation(String chatId) {
        Conversation conversation = Conversation.builder()
                .id(chatId)
                .title("新对话")
                .build();
        conversationRepository.save(conversation);
        log.info("Created conversation with id: {}", chatId);
    }

    @Transactional
    public void deleteConversation(String chatId) {
        log.info("Deleting conversation: {}", chatId);
        if (!conversationRepository.existsById(chatId)) {
            throw new NotFoundException("对话不存在: " + chatId);
        }
        chatMessageRepository.deleteByConversationId(chatId);
        conversationRepository.deleteById(chatId);
        log.info("Deleted conversation: {}", chatId);
    }

    public boolean conversationExists(String chatId) {
        return conversationRepository.existsById(chatId);
    }
}