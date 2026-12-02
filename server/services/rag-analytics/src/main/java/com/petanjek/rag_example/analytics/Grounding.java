package com.petanjek.rag_example.analytics;

import java.util.Collection;
import java.util.Objects;

public enum Grounding {
    PRETRAINED,
    WEAK,
    STRONG;

    static final double STRONG_MARGIN_RATIO = 0.3;
    private static final double MAX_SIMILARITY = 1.0;

    public static Grounding of(Collection<RAGTurnHit> ragTurnHits, double similarityThreshold) {
        if (ragTurnHits.isEmpty()) {
            return PRETRAINED;
        }

        double maxScore = ragTurnHits.stream()
                .map(RAGTurnHit::score)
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
