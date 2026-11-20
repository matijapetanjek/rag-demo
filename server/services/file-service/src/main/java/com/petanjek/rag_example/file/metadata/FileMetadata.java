package com.petanjek.rag_example.file.metadata;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("file_metadata")
public record FileMetadata(
        @Id Long id,
        String filename,
        String originalFilename,
        String fileType,
        Long fileSize,
        Instant createdAt,
        String absolutePath,
        VectorizationStatus vectorizationStatus) {
}