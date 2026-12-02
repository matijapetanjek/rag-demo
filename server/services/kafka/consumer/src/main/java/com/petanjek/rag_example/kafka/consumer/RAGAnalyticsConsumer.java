package com.petanjek.rag_example.kafka.consumer;

import com.petanjek.rag_example.analytics.ChatTurn;
import com.petanjek.rag_example.analytics.Grounding;
import com.petanjek.rag_example.analytics.RAGHit;
import com.petanjek.rag_example.analytics.RAGTurn;
import com.petanjek.rag_example.analytics.RAGTurnHit;
import com.petanjek.rag_example.analytics.RAGTurnRepository;
import com.petanjek.rag_example.kafka.config.KafkaTopicsConfig;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Matija Petanjek
 */
@Component
public class RAGAnalyticsConsumer {

    private final RAGTurnRepository ragTurnRepository;
    private final JsonMapper jsonMapper;

    public RAGAnalyticsConsumer(RAGTurnRepository ragTurnRepository, JsonMapper jsonMapper) {
        this.ragTurnRepository = ragTurnRepository;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    @KafkaListener(topics = KafkaTopicsConfig.CONVERSATION_MESSAGES_TOPIC, groupId = "rag-analytics")
    public void consume(String payload) {
        ChatTurn chatTurn = jsonMapper.readValue(payload, ChatTurn.class);

        if (ragTurnRepository.existsByEventId(chatTurn.eventId())) {
            return;
        }

        ragTurnRepository.save(toRAGTurn(chatTurn));
    }

    private static RAGTurn toRAGTurn(ChatTurn chatTurn) {
        Set<RAGTurnHit> ragTurnHits = chatTurn.ragHits().stream()
                .map(RAGAnalyticsConsumer::toRAGTurnHit)
                .collect(Collectors.toSet());

        return new RAGTurn(
                null,
                chatTurn.eventId(),
                chatTurn.conversationId(),
                chatTurn.conversationMessageId(),
                chatTurn.occurredAt(),
                chatTurn.question(),
                Grounding.of(ragTurnHits, chatTurn.similarityThreshold()),
                chatTurn.similarityThreshold(),
                ragTurnHits);
    }

    private static RAGTurnHit toRAGTurnHit(RAGHit ragHit) {
        return new RAGTurnHit(null, ragHit.id(), ragHit.fileName(), ragHit.pageNumber(), ragHit.score());
    }
}
