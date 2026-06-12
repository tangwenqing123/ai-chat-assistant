package com.example.aichatassistant.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "conversation_id", length = 36, nullable = false)
    private String conversationId;

    @Column(name = "role", length = 20, nullable = false)
    private String role;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "is_tool_call")
    @Builder.Default
    private Boolean isToolCall = false;

    @Column(name = "tool_name", length = 100)
    private String toolName;

    @Column(name = "sources", columnDefinition = "TEXT")
    private String sources;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}