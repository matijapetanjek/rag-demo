package com.petanjek.rag_example.analytics;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Table("rag_turn")
public record RAGTurn(
        @Id Long id,
        UUID eventId,
        UUID conversationId,
        Long conversationMessageId,
        Instant occurredAt,
        String question,
        Grounding grounding,
        double similarityThreshold,
        @MappedCollection(idColumn = "rag_turn_id") Set<RAGTurnHit> ragTurnHits) {
}
