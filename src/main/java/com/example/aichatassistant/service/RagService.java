package com.example.aichatassistant.service;

import com.example.aichatassistant.dto.RagQueryRequest;
import com.example.aichatassistant.entity.KnowledgeDocument;
import com.example.aichatassistant.repository.KnowledgeDocumentRepository;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private final EmbeddingModel embeddingModel;
    private final EmbeddingStore<String> embeddingStore;
    private final ChatLanguageModel chatLanguageModel;
    private final KnowledgeDocumentRepository documentRepository;

    @Value("${knowledge-base.path:./data/docs}")
    private String docsPath;

    @Transactional
    public String addDocument(String filePath) {
        log.info("Adding document to knowledge base: {}", filePath);
        
        Path path = Paths.get(docsPath, filePath);
        File file = path.toFile();
        
        if (!file.exists()) {
            return "文件不存在: " + filePath;
        }

        if (documentRepository.existsByFilePath(filePath)) {
            return "文件已存在于知识库中: " + filePath;
        }

        try {
            String content = Files.readString(path);
            List<String> chunks = splitText(content, 512, 128);
            
            for (String chunk : chunks) {
                Embedding embedding = embeddingModel.embed(chunk).content();
                embeddingStore.add(embedding, chunk);
            }

            KnowledgeDocument docEntity = KnowledgeDocument.builder()
                    .id(UUID.randomUUID().toString())
                    .fileName(file.getName())
                    .filePath(filePath)
                    .content(content)
                    .fileSize(file.length())
                    .fileType(getFileType(file.getName()))
                    .build();
            documentRepository.save(docEntity);

            log.info("Document added successfully: {}", filePath);
            return "文档添加成功，共生成 " + chunks.size() + " 个向量片段";
        } catch (Exception e) {
            log.error("Error adding document: {}", e.getMessage());
            return "添加文档失败: " + e.getMessage();
        }
    }

    public String query(RagQueryRequest request) {
        log.info("Performing RAG query: {}", request.getQuery());
        
        Embedding queryEmbedding = embeddingModel.embed(request.getQuery()).content();
        List<EmbeddingMatch<String>> matches = embeddingStore.findRelevant(
                queryEmbedding, 
                request.getTopK(), 
                request.getSimilarityThreshold()
        );

        if (matches.isEmpty()) {
            return "知识库中未找到相关信息";
        }

        String context = matches.stream()
                .map(EmbeddingMatch::embedded)
                .reduce((a, b) -> a + "\n\n" + b)
                .orElse("");

        String prompt = String.format("基于以下上下文回答问题：\n\n%s\n\n问题：%s\n\n请根据上述上下文回答，如果上下文没有相关信息，请说明无法回答。",
                context, request.getQuery());

        dev.langchain4j.model.output.Response<dev.langchain4j.data.message.AiMessage> response = chatLanguageModel.generate(
                new ArrayList<>(List.of(dev.langchain4j.data.message.UserMessage.from(prompt)))
        );

        return response.content().text();
    }

    public List<KnowledgeDocument> listDocuments() {
        log.info("Listing all knowledge documents");
        return documentRepository.findAll();
    }

    @Transactional
    public String deleteDocument(String docId) {
        log.info("Deleting document: {}", docId);
        
        if (!documentRepository.existsById(docId)) {
            return "文档不存在: " + docId;
        }
        
        documentRepository.deleteById(docId);
        log.info("Document deleted: {}", docId);
        return "文档删除成功";
    }

    private String getFileType(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        if (lastDot > 0) {
            return fileName.substring(lastDot + 1).toLowerCase();
        }
        return "unknown";
    }

    private List<String> splitText(String text, int chunkSize, int overlap) {
        List<String> chunks = new ArrayList<>();
        int start = 0;
        int end = chunkSize;
        
        while (start < text.length()) {
            end = Math.min(start + chunkSize, text.length());
            String chunk = text.substring(start, end);
            chunks.add(chunk);
            
            if (end == text.length()) {
                break;
            }
            
            start = end - overlap;
            if (start < 0) {
                start = 0;
            }
        }
        
        return chunks;
    }
}