package com.petanjek.rag_example.kafka.consumer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class GroundingTest {

    @Test
    void noHitsIsPretrained() {
        assertThat(Grounding.of(List.of())).isEqualTo(Grounding.PRETRAINED);
    }

    @Test
    void bestHitBelowThresholdIsWeak() {
        assertThat(Grounding.of(List.of(ragHit(0.55), ragHit(0.6)))).isEqualTo(Grounding.WEAK);
    }

    @Test
    void bestHitAtThresholdIsStrong() {
        assertThat(Grounding.of(List.of(ragHit(0.55), ragHit(Grounding.STRONG_MIN_SCORE)))).isEqualTo(Grounding.STRONG);
    }

    @Test
    void hitsWithoutScoreAreWeak() {
        assertThat(Grounding.of(List.of(ragHit(null)))).isEqualTo(Grounding.WEAK);
    }

    private static RAGHit ragHit(Double score) {
        return new RAGHit("vector-store-id", "manual.pdf", 1, score);
    }
}
