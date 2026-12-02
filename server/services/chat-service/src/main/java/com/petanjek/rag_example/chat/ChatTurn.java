package com.petanjek.rag_example.chat;

import com.petanjek.rag_example.kafka.producer.outbox.Event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ChatTurn(
        int schemaVersion,
        UUID eventId,
        UUID conversationId,
        Instant occurredAt,
        String question,
        String answer,
        double similarityThreshold,
        List<RAGHit> ragHits) implements Event {

    private static final int SCHEMA_VERSION = 1;

    public static ChatTurn of(
            UUID conversationId, String question, String answer, double similarityThreshold, List<RAGHit> ragHits) {
        return new ChatTurn(
                SCHEMA_VERSION, UUID.randomUUID(), conversationId, Instant.now(), question, answer, similarityThreshold,
                ragHits);
    }

    @Override
    public String key() {
        return conversationId.toString();
    }
}