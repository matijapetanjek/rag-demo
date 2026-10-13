package com.petanjek.rag_example.conversation.web;

import com.petanjek.rag_example.conversation.Conversation;
import com.petanjek.rag_example.conversation.ConversationMemory;
import com.petanjek.rag_example.conversation.ConversationService;
import com.petanjek.rag_example.conversation.web.dto.ConversationDetailResponse;
import com.petanjek.rag_example.conversation.web.dto.ConversationMessageResponse;
import com.petanjek.rag_example.conversation.web.dto.ConversationPageResponse;
import com.petanjek.rag_example.conversation.web.dto.ConversationResponse;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/conversations")
public class ConversationController {

	private final ConversationService conversationService;
	private final ConversationMemory conversationMemory;

	public ConversationController(ConversationService conversationService, ConversationMemory conversationMemory) {
		this.conversationService = conversationService;
		this.conversationMemory = conversationMemory;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ConversationResponse create() {
		return ConversationResponse.from(conversationService.create());
	}

	@GetMapping
	public ConversationPageResponse list(
			@PageableDefault(sort = "lastActivityAt", direction = Sort.Direction.DESC) Pageable pageable) {
		return ConversationPageResponse.from(conversationService.list(pageable));
	}

	/**
	 * Opens an existing conversation for chatting: loads its chat memory and returns its history for display.
	 */
	@PostMapping("/{id}/resume")
	public ConversationDetailResponse resume(@PathVariable UUID id) {
		Conversation conversation = conversationService.get(id);
		conversationMemory.loadIfEmpty(id);
		return ConversationDetailResponse.from(conversation, conversationService.getConversationMessages(id));
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@PathVariable UUID id) {
		conversationService.delete(id);
		conversationMemory.clear(id);
	}

	@GetMapping("/{id}/messages")
	public List<ConversationMessageResponse> messages(@PathVariable UUID id) {
		return conversationService.getConversationMessages(id).stream()
				.map(ConversationMessageResponse::from)
				.toList();
	}
}