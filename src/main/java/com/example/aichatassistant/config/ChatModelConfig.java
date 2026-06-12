package com.example.aichatassistant.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "ai")
public class ChatModelConfig {

    private String apiKey;
    private String baseUrl;
    private String model;

    @Value("${ai.api-key:}")
    private String apiKeyValue;

    @Bean
    public ChatLanguageModel chatLanguageModel() {
        log.info("Initializing ChatLanguageModel with baseUrl: {}", baseUrl);
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(model)
                .temperature(0.7)
                .maxTokens(4096)
                .build();
    }

    @PostConstruct
    public void validateApiKey() {
        log.info("Validating AI API Key...");
        
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.error("AI API Key is not configured! Please set 'ai.api-key' in application.yml");
            throw new IllegalStateException("AI API Key is required. Please configure 'ai.api-key' in application.yml");
        }

        if (apiKey.startsWith("sk-") && apiKey.length() > 20) {
            log.info("AI API Key validation passed (key starts with 'sk-')");
            
            // 可选：尝试验证API Key是否有效
            validateApiKeyWithTest();
        } else {
            log.warn("AI API Key format looks unusual: {}", maskApiKey(apiKey));
        }
    }

    private void validateApiKeyWithTest() {
        try {
            RestTemplate restTemplate = new RestTemplate();
            String testUrl = baseUrl + "/models";
            
            var headers = new org.springframework.http.HttpHeaders();
            headers.set("Authorization", "Bearer " + apiKey);
            var entity = new org.springframework.http.HttpEntity<>(headers);
            
            var response = restTemplate.exchange(
                testUrl,
                org.springframework.http.HttpMethod.GET,
                entity,
                Map.class
            );
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("AI API Key is valid! Successfully connected to {}", baseUrl);
            }
        } catch (Exception e) {
            log.warn("Could not validate API Key with test request: {}. API may still work.", e.getMessage());
        }
    }

    private String maskApiKey(String key) {
        if (key == null || key.length() < 8) {
            return "***";
        }
        return key.substring(0, 4) + "***" + key.substring(key.length() - 4);
    }
}