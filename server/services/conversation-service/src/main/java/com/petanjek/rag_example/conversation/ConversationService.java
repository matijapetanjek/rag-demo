package com.petanjek.rag_example.conversation;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

@Service
public class ConversationService {

	private static final int TITLE_MAX_LENGTH = 200;

	private final ConversationRepository conversationRepository;
	private final ConversationMessageRepository messageRepository;
	private final JdbcAggregateTemplate jdbcAggregateTemplate;

	public ConversationService(
			ConversationRepository conversationRepository,
			ConversationMessageRepository messageRepository,
			JdbcAggregateTemplate jdbcAggregateTemplate) {
		this.conversationRepository = conversationRepository;
		this.messageRepository = messageRepository;
		this.jdbcAggregateTemplate = jdbcAggregateTemplate;
	}

	/**
	 * Uses {@code insert} rather than {@code save}: the UUID is assigned here, and {@code save} treats a
	 * non-null id as an existing row and would issue an UPDATE.
	 */
	public Conversation create() {
		Instant now = Instant.now();
		Conversation conversation = new Conversation(UUID.randomUUID(), null, now, now);
		return jdbcAggregateTemplate.insert(conversation);
	}

	public Page<Conversation> list(Pageable pageable) {
		return conversationRepository.findAll(pageable);
	}

	public Conversation get(UUID conversationId) {
		return conversationRepository.findById(conversationId)
				.orElseThrow(() -> new ConversationNotFoundException(conversationId));
	}

	/**
	 * Messages are removed by the {@code ON DELETE CASCADE} foreign key.
	 */
	@Transactional
	public void delete(UUID conversationId) {
		get(conversationId);
		conversationRepository.deleteById(conversationId);
	}

	/**
	 * The first exchange also titles the conversation, which is created untitled.
	 */
	@Transactional
	public ConversationMessage update(UUID conversationId, String userText, String assistantText) {
		Instant now = Instant.now();
		List<ConversationMessage> conversationMessages = messageRepository.saveAll(List.of(
				new ConversationMessage(null, conversationId, ConversationMessage.Role.USER, userText, now),
				new ConversationMessage(null, conversationId, ConversationMessage.Role.ASSISTANT, assistantText, now)));
		conversationRepository.updateLastActivityAt(conversationId, now);
		conversationRepository.updateTitleIfAbsent(conversationId, toTitle(userText));
		return conversationMessages.getLast();
	}

	public List<ConversationMessage> getConversationMessages(UUID conversationId) {
		get(conversationId);
		return messageRepository.findByConversationIdOrderByIdAsc(conversationId);
	}

	/**
	 * The last {@code limit} messages, oldest first.
	 */
	public List<ConversationMessage> getConversationMessages(UUID conversationId, int limit) {
		List<ConversationMessage> messages = new ArrayList<>(
				messageRepository.findByConversationIdOrderByIdDesc(conversationId, Limit.of(limit)));
		Collections.reverse(messages);
		return messages;
	}

	private String toTitle(String query) {
		String title = query.strip();
		return title.length() > TITLE_MAX_LENGTH ? title.substring(0, TITLE_MAX_LENGTH) : title;
	}
}