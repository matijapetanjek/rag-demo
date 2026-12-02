package com.petanjek.rag_example.analytics;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("rag_hit")
public record RAGTurnHit(@Id Long id, String vectorStoreId, String fileName, Integer pageNumber, Double score) {
}
