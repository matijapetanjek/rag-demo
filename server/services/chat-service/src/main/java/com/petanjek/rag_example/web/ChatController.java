package com.petanjek.rag_example.web;

import com.petanjek.rag_example.chat.RAGChatService;
import com.petanjek.rag_example.web.dto.ChatErrorEvent;
import com.petanjek.rag_example.web.dto.ChatTokenEvent;
import com.petanjek.rag_example.web.dto.UserPrompt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

/**
 * @author Matija Petanjek
 */
@RestController
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final RAGChatService ragChatService;

    public ChatController(RAGChatService ragChatService) {
        this.ragChatService = ragChatService;
    }

    /**
     * Streams the answer as Server-Sent Events: a {@code token} event per chunk, then {@code done}.
     * A failure after the stream has started cannot change the HTTP status any more, so it is sent as an
     * {@code error} event instead. A missing conversation still fails with 404 before streaming starts.
     */
    @PostMapping(path = "/api/ai-chat/{conversationId}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<Object>> chat(@PathVariable UUID conversationId, @RequestBody UserPrompt userPrompt) {
        return ragChatService.stream(conversationId, userPrompt.query(), userPrompt.similarityThreshold())
            .map(text -> ServerSentEvent.<Object>builder(new ChatTokenEvent(text)).event("token").build())
            .concatWith(Flux.just(ServerSentEvent.builder().event("done").build()))
            .onErrorResume(e -> {
                log.error("Chat stream failed for conversation {}", conversationId, e);
                return Flux.just(ServerSentEvent.<Object>builder(new ChatErrorEvent("Failed to generate an answer"))
                    .event("error")
                    .build());
            });
    }
}