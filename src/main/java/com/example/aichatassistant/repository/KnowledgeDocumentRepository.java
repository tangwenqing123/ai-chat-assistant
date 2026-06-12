package com.example.aichatassistant.repository;

import com.example.aichatassistant.entity.KnowledgeDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface KnowledgeDocumentRepository extends JpaRepository<KnowledgeDocument, String> {

    Optional<KnowledgeDocument> findByFilePath(String filePath);

    boolean existsByFilePath(String filePath);
}