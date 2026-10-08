package com.petanjek.rag_example.conversation;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.PagingAndSortingRepository;

import java.time.Instant;
import java.util.UUID;

public interface ConversationRepository
		extends ListCrudRepository<Conversation, UUID>, PagingAndSortingRepository<Conversation, UUID> {

	@Modifying
	@Query("UPDATE conversation SET last_activity_at = :lastActivityAt WHERE id = :id")
	void updateLastActivityAt(UUID id, Instant lastActivityAt);

	@Modifying
	@Query("UPDATE conversation SET title = :title WHERE id = :id AND title IS NULL")
	void updateTitleIfAbsent(UUID id, String title);
}