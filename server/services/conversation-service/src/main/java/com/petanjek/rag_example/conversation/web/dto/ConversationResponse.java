package com.petanjek.rag_example.conversation.web.dto;

import com.petanjek.rag_example.conversation.Conversation;

import java.time.Instant;
import java.util.UUID;

public record ConversationResponse(UUID id, String title, Instant createdAt, Instant lastActivityAt) {

	public static ConversationResponse from(Conversation conversation) {
		return new ConversationResponse(
				conversation.id(), conversation.title(), conversation.createdAt(), conversation.lastActivityAt());
	}
}