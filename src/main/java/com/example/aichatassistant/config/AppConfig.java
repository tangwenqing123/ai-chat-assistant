package com.example.aichatassistant.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.io.File;

@Slf4j
@Data
@Configuration
@ConfigurationProperties(prefix = "knowledge-base")
public class AppConfig {

    private String path;

    @PostConstruct
    public void init() {
        File dataDir = new File("./data");
        if (!dataDir.exists()) {
            dataDir.mkdirs();
            log.info("Created data directory: {}", dataDir.getAbsolutePath());
        }

        File docsDir = new File(path);
        if (!docsDir.exists()) {
            docsDir.mkdirs();
            log.info("Created knowledge base directory: {}", docsDir.getAbsolutePath());
        }

        File vectorStoreDir = new File("./data/vectorstore");
        if (!vectorStoreDir.exists()) {
            vectorStoreDir.mkdirs();
            log.info("Created vector store directory: {}", vectorStoreDir.getAbsolutePath());
        }
    }
}