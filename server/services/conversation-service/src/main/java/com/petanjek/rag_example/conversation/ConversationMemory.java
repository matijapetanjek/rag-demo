package com.petanjek.rag_example.conversation;

import java.util.UUID;

/**
 * Working memory the chat keeps for a conversation. Implemented by the chat module, so this module
 * can drive memory lifecycle on resume/delete without depending on it.
 */
public interface ConversationMemory {

	void loadIfEmpty(UUID conversationId);

	void clear(UUID conversationId);
}
