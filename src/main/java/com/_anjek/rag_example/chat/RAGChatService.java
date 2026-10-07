package com._anjek.rag_example.chat;

import com._anjek.rag_example.conversation.ConversationService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * @author Matija Petanjek
 */
@Component
public class RAGChatService {

    private final ChatClient chatClient;
    private final ConversationService conversationService;

    public RAGChatService(ChatClient chatClient, ConversationService conversationService) {
        this.chatClient = chatClient;
        this.conversationService = conversationService;
    }

    /**
     * The conversation must already exist. Its chat memory is expected to be loaded via
     * {@link ChatMemoryLoader} when the conversation is resumed.
     */
    public String chat(UUID conversationId, String query) {
        conversationService.get(conversationId);

        String answer = chatClient
            .prompt(query)
            .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId.toString()))
            .call()
            .content();

        conversationService.recordExchange(conversationId, query, answer);

        return answer;
    }
}
