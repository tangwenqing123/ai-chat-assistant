package com.example.aichatassistant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRequest {

    private String chatId;

    @NotBlank(message = "消息内容不能为空")
    @Size(min = 1, max = 10000, message = "消息内容长度必须在1到10000个字符之间")
    private String message;

    @Builder.Default
    private Boolean structuredOutput = false;

    @Builder.Default
    private Boolean toolEnabled = false;

    @Builder.Default
    private Boolean ragEnabled = false;
}