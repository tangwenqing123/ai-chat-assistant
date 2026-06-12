package com.example.aichatassistant.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RagQueryRequest {

    @NotBlank(message = "查询内容不能为空")
    private String query;

    @Builder.Default
    private Integer topK = 3;

    @Builder.Default
    private Double similarityThreshold = 0.7;
}