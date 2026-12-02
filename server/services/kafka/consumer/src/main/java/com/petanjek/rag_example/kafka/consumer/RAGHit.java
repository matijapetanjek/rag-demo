package com.petanjek.rag_example.kafka.consumer;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RAGHit(String id, String fileName, Integer pageNumber, Double score) {
}
