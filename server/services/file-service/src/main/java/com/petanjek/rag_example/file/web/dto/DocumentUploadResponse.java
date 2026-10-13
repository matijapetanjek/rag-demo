package com.petanjek.rag_example.file.web.dto;

import java.util.List;

public record DocumentUploadResponse(List<UploadedDocument> uploaded, List<RejectedDocument> rejected) {

	public record UploadedDocument(String originalFilename, String storedFilename, String contentType, long size) {
	}

	public record RejectedDocument(String originalFilename, String reason) {
	}
}