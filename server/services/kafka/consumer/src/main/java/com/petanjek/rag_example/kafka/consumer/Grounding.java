package com.petanjek.rag_example.kafka.consumer;

import java.util.List;
import java.util.Objects;

public enum Grounding {
    PRETRAINED,
    WEAK,
    STRONG;

    static final double STRONG_MARGIN_RATIO = 0.3;
    private static final double MAX_SIMILARITY = 1.0;

    static Grounding of(List<RAGHit> ragHits, double similarityThreshold) {
        if (ragHits.isEmpty()) {
            return PRETRAINED;
        }

        double maxScore = ragHits.stream()
                .map(RAGHit::score)
                .filter(Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .max()
                .orElse(0);

        return maxScore >= strongMinScore(similarityThreshold) ? STRONG : WEAK;
    }

    static double strongMinScore(double similarityThreshold) {
        return similarityThreshold + STRONG_MARGIN_RATIO * (MAX_SIMILARITY - similarityThreshold);
    }
}
