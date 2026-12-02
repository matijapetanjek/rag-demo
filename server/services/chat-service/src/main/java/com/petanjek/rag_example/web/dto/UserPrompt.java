package com.petanjek.rag_example.web.dto;

/**
 * @author Matija Petanjek
 */
public record UserPrompt(String query, Double similarityThreshold) {

    public UserPrompt {
        if (similarityThreshold == null || similarityThreshold < 0.0 || similarityThreshold > 1.0) {
            throw new IllegalArgumentException("similarityThreshold must be between 0.0 and 1.0");
        }
    }
}