package com.example.aichatassistant.service;

import com.example.aichatassistant.dto.ChatRequest;
import com.example.aichatassistant.dto.ChatResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ChatServiceTest {

    @Autowired
    private ChatService chatService;

    @Test
    void testChatWithNewConversation() {
        ChatRequest request = ChatRequest.builder()
                .message("你好")
                .build();
        
        ChatResponse response = chatService.chat(request);
        
        assertNotNull(response);
        assertNotNull(response.getChatId());
        assertNotNull(response.getMessageId());
        assertNotNull(response.getResponse());
    }

    @Test
    void testChatWithStructuredOutput() {
        ChatRequest request = ChatRequest.builder()
                .message("请介绍一下自己")
                .structuredOutput(true)
                .build();
        
        ChatResponse response = chatService.chat(request);
        
        assertNotNull(response);
        assertNotNull(response.getResponse());
    }

    @Test
    void testChatWithToolEnabled() {
        ChatRequest request = ChatRequest.builder()
                .message("计算 2 + 3 * 4")
                .toolEnabled(true)
                .build();
        
        ChatResponse response = chatService.chat(request);
        
        assertNotNull(response);
        assertNotNull(response.getResponse());
        assertTrue(response.getToolUsed());
    }

    @Test
    void testListConversations() {
        var conversations = chatService.listConversations();
        assertNotNull(conversations);
    }
}