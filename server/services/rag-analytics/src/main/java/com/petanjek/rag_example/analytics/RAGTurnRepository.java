package com.petanjek.rag_example.analytics;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

public interface RAGTurnRepository extends ListCrudRepository<RAGTurn, Long> {

    List<RAGTurn> findByConversationId(UUID conversationId);

    boolean existsByEventId(UUID eventId);
}
