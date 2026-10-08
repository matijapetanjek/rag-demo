package com.petanjek.rag_example.conversation;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.UUID;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ConversationNotFoundException extends RuntimeException {

	public ConversationNotFoundException(UUID conversationId) {
		super("Conversation not found: " + conversationId);
	}
}