package com.petanjek.rag_example.kafka.consumer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChatTurn(
        UUID eventId,
        UUID conversationId,
        Instant occurredAt,
        String question,
        double similarityThreshold,
        List<RAGHit> ragHits) {

    public ChatTurn {
        ragHits = ragHits == null ? List.of() : ragHits;
    }
}
