package com.example.aichatassistant.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponse {

    private String chatId;

    private String messageId;

    private String response;

    private LocalDateTime timestamp;

    private List<String> sources;

    private Boolean toolUsed;
}