package com.petanjek.rag_example.conversation.web.dto;

import com.petanjek.rag_example.conversation.ConversationMessage;

import java.time.Instant;

public record ConversationMessageResponse(
		Long id, ConversationMessage.Role role, String content, Instant createdAt) {

	public static ConversationMessageResponse from(ConversationMessage message) {
		return new ConversationMessageResponse(message.id(), message.role(), message.content(), message.createdAt());
	}
}