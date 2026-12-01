package com.petanjek.rag_example.chat;

import org.springframework.ai.document.Document;

import java.util.Map;

public record RAGHit(String id, String fileName, Integer pageNumber, Double score) {

    private static final String FILE_NAME = "file_name";
    private static final String PAGE_NUMBER = "page_number";

    static RAGHit of(Document document) {
        Map<String, Object> metadata = document.getMetadata();

        return new RAGHit(
                document.getId(),
                (String) metadata.get(FILE_NAME),
                (Integer) metadata.get(PAGE_NUMBER),
                document.getScore());
    }
}
