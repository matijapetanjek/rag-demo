package com.petanjek.rag_example.conversation;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

@Table("conversation")
public record Conversation(
		@Id UUID id,
		String title,
		Instant createdAt,
		Instant lastActivityAt) {
}