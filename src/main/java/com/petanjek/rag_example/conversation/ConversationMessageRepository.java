package com.petanjek.rag_example.conversation;

import org.springframework.data.domain.Limit;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;
import java.util.UUID;

public interface ConversationMessageRepository extends ListCrudRepository<ConversationMessage, Long> {

	List<ConversationMessage> findByConversationIdOrderByIdAsc(UUID conversationId);

	List<ConversationMessage> findByConversationIdOrderByIdDesc(UUID conversationId, Limit limit);
}