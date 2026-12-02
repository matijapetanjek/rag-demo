package com.petanjek.rag_example.web.dto;

import com.petanjek.rag_example.analytics.Grounding;
import com.petanjek.rag_example.analytics.RAGTurn;
import com.petanjek.rag_example.analytics.RAGTurnHit;

import java.util.Comparator;
import java.util.List;

public record RAGTurnResponse(
        Long conversationMessageId, Grounding grounding, double similarityThreshold, List<RAGHitResponse> ragHits) {

    private static final Comparator<RAGTurnHit> HIGHEST_SCORE_FIRST =
            Comparator.comparing(RAGTurnHit::score, Comparator.nullsLast(Comparator.reverseOrder()));

    public static RAGTurnResponse from(RAGTurn ragTurn) {
        return new RAGTurnResponse(
                ragTurn.conversationMessageId(),
                ragTurn.grounding(),
                ragTurn.similarityThreshold(),
                ragTurn.ragTurnHits().stream().sorted(HIGHEST_SCORE_FIRST).map(RAGHitResponse::from).toList());
    }
}
