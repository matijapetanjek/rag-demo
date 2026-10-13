package com.petanjek.rag_example.conversation.web.dto;

import com.petanjek.rag_example.conversation.Conversation;
import com.petanjek.rag_example.conversation.ConversationMessage;

import java.util.List;

public record ConversationDetailResponse(ConversationResponse conversation, List<ConversationMessageResponse> messages) {

	public static ConversationDetailResponse from(Conversation conversation, List<ConversationMessage> messages) {
		return new ConversationDetailResponse(
				ConversationResponse.from(conversation),
				messages.stream().map(ConversationMessageResponse::from).toList());
	}
}