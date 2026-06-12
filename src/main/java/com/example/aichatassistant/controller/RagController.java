package com.example.aichatassistant.controller;

import com.example.aichatassistant.dto.RagQueryRequest;
import com.example.aichatassistant.entity.KnowledgeDocument;
import com.example.aichatassistant.service.RagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    @PostMapping("/docs")
    public ResponseEntity<Map<String, String>> addDocument(@RequestBody Map<String, String> request) {
        String filePath = request.get("filePath");
        log.info("POST /api/rag/docs - filePath: {}", filePath);
        String result = ragService.addDocument(filePath);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @GetMapping("/docs")
    public ResponseEntity<List<KnowledgeDocument>> listDocuments() {
        log.info("GET /api/rag/docs");
        List<KnowledgeDocument> documents = ragService.listDocuments();
        return ResponseEntity.ok(documents);
    }

    @GetMapping("/docs/{docId}")
    public ResponseEntity<KnowledgeDocument> getDocument(@PathVariable String docId) {
        log.info("GET /api/rag/docs/{}", docId);
        return ragService.listDocuments().stream()
                .filter(doc -> doc.getId().equals(docId))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/docs/{docId}")
    public ResponseEntity<Map<String, String>> deleteDocument(@PathVariable String docId) {
        log.info("DELETE /api/rag/docs/{}", docId);
        String result = ragService.deleteDocument(docId);
        return ResponseEntity.ok(Map.of("message", result));
    }

    @PostMapping("/query")
    public ResponseEntity<Map<String, String>> query(@Valid @RequestBody RagQueryRequest request) {
        log.info("POST /api/rag/query - query: {}", request.getQuery());
        String result = ragService.query(request);
        return ResponseEntity.ok(Map.of("answer", result));
    }
}