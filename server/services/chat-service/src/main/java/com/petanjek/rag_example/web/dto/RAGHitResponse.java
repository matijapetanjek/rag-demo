package com.petanjek.rag_example.web.dto;

import com.petanjek.rag_example.analytics.RAGTurnHit;

public record RAGHitResponse(String id, String fileName, Integer pageNumber, Double score) {

    public static RAGHitResponse from(RAGTurnHit ragTurnHit) {
        return new RAGHitResponse(
                ragTurnHit.vectorStoreId(), ragTurnHit.fileName(), ragTurnHit.pageNumber(), ragTurnHit.score());
    }
}
