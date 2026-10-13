package com.petanjek.rag_example.conversation.web.dto;

import com.petanjek.rag_example.conversation.Conversation;
import org.springframework.data.domain.Page;

import java.util.List;

public record ConversationPageResponse(
		List<ConversationResponse> content, int page, int size, long totalElements, int totalPages) {

	public static ConversationPageResponse from(Page<Conversation> page) {
		List<ConversationResponse> items = page.getContent().stream()
				.map(ConversationResponse::from)
				.toList();

		return new ConversationPageResponse(
				items, page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
	}
}