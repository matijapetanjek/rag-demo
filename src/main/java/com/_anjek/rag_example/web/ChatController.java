package com._anjek.rag_example.web;

import com._anjek.rag_example.chat.RAGChatService;
import com._anjek.rag_example.web.dto.ChatReplyResponse;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * @author Matija Petanjek
 */
@RestController
public class ChatController {

    private final RAGChatService ragChatService;

    public ChatController(RAGChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    @PostMapping("/api/ai-chat/{conversationId}")
    public ChatReplyResponse chat(@PathVariable UUID conversationId, @RequestBody UserPrompt userPrompt) {
        return new ChatReplyResponse(ragChatService.chat(conversationId, userPrompt.query()));
    }
}
