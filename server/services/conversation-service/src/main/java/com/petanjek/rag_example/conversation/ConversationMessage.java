package com.petanjek.rag_example.conversation;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * Its own aggregate (not a collection inside {@link Conversation}) so that appending a message is a single
 * INSERT. Spring Data JDBC rewrites all child rows when an aggregate root is saved.
 */
@Table("conversation_message")
public record ConversationMessage(
		@Id Long id,
		UUID conversationId,
		Role role,
		String content,
		Instant createdAt) {

	public enum Role {
		USER, ASSISTANT
	}
}