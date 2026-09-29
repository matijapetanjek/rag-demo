package com._anjek.rag_example.storage;

public record StoredFile(String originalFilename, String storedFilename, String contentType, long size) {
}
