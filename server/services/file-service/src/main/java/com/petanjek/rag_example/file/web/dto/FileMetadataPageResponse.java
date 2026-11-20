package com.petanjek.rag_example.file.web.dto;

import com.petanjek.rag_example.file.metadata.FileMetadata;
import com.petanjek.rag_example.file.metadata.VectorizationStatus;
import org.springframework.data.domain.Page;

import java.time.Instant;
import java.util.List;

public record FileMetadataPageResponse(
		List<Item> content, int page, int size, long totalElements, int totalPages) {

	public record Item(
			Long id, String originalFilename, String fileType, Long fileSize, Instant createdAt,
			VectorizationStatus vectorizationStatus) {
	}

	public static FileMetadataPageResponse from(Page<FileMetadata> page) {
		List<Item> items = page.getContent().stream()
				.map(metadata -> new Item(
						metadata.id(), metadata.originalFilename(), metadata.fileType(), metadata.fileSize(),
						metadata.createdAt(), metadata.vectorizationStatus()))
				.toList();

		return new FileMetadataPageResponse(
				items, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
	}
}