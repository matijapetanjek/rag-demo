package com.petanjek.rag_example.chat;

import com.google.genai.Documents;
import com.petanjek.rag_example.conversation.ConversationService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor.DOCUMENT_CONTEXT;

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
    public Flux<String> stream(UUID conversationId, String query, double similarityThreshold) {
        conversationService.get(conversationId);

        // Deferred so that every subscription accumulates its own answer.
        return Flux.defer(() -> {
            StringBuilder answer = new StringBuilder();
            List<Document> ragDocuments = new ArrayList<>();

            return chatClient
                .prompt(query)
                .advisors(advisorSpec -> advisorSpec
                    .param(ChatMemory.CONVERSATION_ID, conversationId.toString())
                    .param(RequestThresholdVectorStoreDocumentRetriever.SIMILARITY_THRESHOLD, similarityThreshold))
                .stream()
                .chatResponse()
                .doOnNext(chatResponse -> {
                    if (ragDocuments.isEmpty()) {
                        ragDocuments.addAll(chatResponse.getMetadata().getOrDefault(DOCUMENT_CONTEXT, List.of()));
                    }
                })
                .mapNotNull(chatResponse -> chatResponse.getResult().getOutput().getText())
                .doOnNext(answer::append)
                .doOnComplete(() -> chatTurnRecorder.record(
                    conversationId, query, answer.toString(), similarityThreshold, ragDocuments));
        });
    }
}