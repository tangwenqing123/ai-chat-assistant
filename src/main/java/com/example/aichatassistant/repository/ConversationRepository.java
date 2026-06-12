package com.example.aichatassistant.repository;

import com.example.aichatassistant.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {

    List<Conversation> findAllByOrderByUpdatedAtDesc();

    @Query("SELECT c FROM Conversation c WHERE c.id = :conversationId")
    Conversation findByConversationId(String conversationId);
}