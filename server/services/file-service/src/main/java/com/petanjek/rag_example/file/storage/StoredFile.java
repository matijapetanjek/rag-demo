package com.petanjek.rag_example.file.storage;

import java.nio.file.Path;

public record StoredFile(
        String originalFilename, String storedFilename, Path path, String contentType, long size) {
}