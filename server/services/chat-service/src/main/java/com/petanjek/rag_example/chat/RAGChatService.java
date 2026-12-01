package com.petanjek.rag_example.chat;

import com.petanjek.rag_example.conversation.ConversationService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.UUID;

/**
 * @author Matija Petanjek
 */
@Component
public class RAGChatService {

    private final ChatClient chatClient;
    private final ConversationService conversationService;
    private final ChatTurnRecorder chatTurnRecorder;

    public RAGChatService(
            ChatClient chatClient, ConversationService conversationService, ChatTurnRecorder chatTurnRecorder) {
        this.chatClient = chatClient;
        this.conversationService = conversationService;
        this.chatTurnRecorder = chatTurnRecorder;
    }

    /**
     * Streams the answer token by token. The conversation must already exist; its chat memory is expected
     * to be loaded via {@link ChatMemoryLoader} when the conversation is resumed.
     * <p>
     * The existence check runs eagerly, so a missing conversation fails the request before streaming starts.
     * The exchange is persisted only when the stream completes; a cancelled stream (client disconnect) is not saved.
     */
    public Flux<String> stream(UUID conversationId, String query) {
        conversationService.get(conversationId);

        // Deferred so that every subscription accumulates its own answer.
        return Flux.defer(() -> {
            StringBuilder answer = new StringBuilder();

            return chatClient
                .prompt(query)
                .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId.toString()))
                .stream()
                .content()
                .doOnNext(answer::append)
                .doOnComplete(() -> chatTurnRecorder.record(conversationId, query, answer.toString()));
        });
    }
}