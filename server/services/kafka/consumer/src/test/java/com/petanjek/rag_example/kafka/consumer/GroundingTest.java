package com.petanjek.rag_example.kafka.consumer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class GroundingTest {

    private static final double SIMILARITY_THRESHOLD = 0.7;

    @Test
    void noHitsIsPretrained() {
        assertThat(Grounding.of(List.of(), SIMILARITY_THRESHOLD)).isEqualTo(Grounding.PRETRAINED);
    }

    @Test
    void bestHitJustAboveSimilarityThresholdIsWeak() {
        assertThat(Grounding.of(List.of(ragHit(0.71), ragHit(0.75)), SIMILARITY_THRESHOLD)).isEqualTo(Grounding.WEAK);
    }

    @Test
    void bestHitAtStrongMinScoreIsStrong() {
        double strongMinScore = Grounding.strongMinScore(SIMILARITY_THRESHOLD);

        assertThat(Grounding.of(List.of(ragHit(0.71), ragHit(strongMinScore)), SIMILARITY_THRESHOLD))
                .isEqualTo(Grounding.STRONG);
    }

    @Test
    void strongMinScoreScalesWithSimilarityThreshold() {
        assertThat(Grounding.strongMinScore(0.0)).isCloseTo(0.3, within(1e-9));
        assertThat(Grounding.strongMinScore(0.7)).isCloseTo(0.79, within(1e-9));
        assertThat(Grounding.strongMinScore(1.0)).isCloseTo(1.0, within(1e-9));
    }

    @Test
    void hitsWithoutScoreAreWeak() {
        assertThat(Grounding.of(List.of(ragHit(null)), SIMILARITY_THRESHOLD)).isEqualTo(Grounding.WEAK);
    }

    private static RAGHit ragHit(Double score) {
        return new RAGHit("vector-store-id", "manual.pdf", 1, score);
    }
}
