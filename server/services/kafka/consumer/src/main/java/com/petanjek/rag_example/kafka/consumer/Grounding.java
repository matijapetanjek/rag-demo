package com.petanjek.rag_example.kafka.consumer;

import java.util.List;
import java.util.Objects;

public enum Grounding {
    PRETRAINED,
    WEAK,
    STRONG;

    static final double STRONG_MIN_SCORE = 0.65;

    static Grounding of(List<RAGHit> ragHits) {
        if (ragHits.isEmpty()) {
            return PRETRAINED;
        }

        double maxScore = ragHits.stream()
                .map(RAGHit::score)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0);

        return maxScore >= STRONG_MIN_SCORE ? STRONG : WEAK;
    }
}
