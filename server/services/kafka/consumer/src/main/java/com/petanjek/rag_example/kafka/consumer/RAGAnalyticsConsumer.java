package com.petanjek.rag_example.kafka.consumer;

import com.petanjek.rag_example.kafka.config.KafkaTopicsConfig;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.sql.Timestamp;
import java.util.Optional;

/**
 * @author Matija Petanjek
 */
@Component
public class RAGAnalyticsConsumer {

    private final JdbcClient jdbcClient;
    private final JsonMapper jsonMapper;

    public RAGAnalyticsConsumer(JdbcClient jdbcClient, JsonMapper jsonMapper) {
        this.jdbcClient = jdbcClient;
        this.jsonMapper = jsonMapper;
    }

    @Transactional
    @KafkaListener(topics = KafkaTopicsConfig.CONVERSATION_MESSAGES_TOPIC, groupId = "rag-analytics")
    public void consume(String payload) {
        ChatTurn chatTurn = jsonMapper.readValue(payload, ChatTurn.class);

        Optional<Long> ragTurnId = jdbcClient.sql("""
                        INSERT INTO rag_turn (event_id, conversation_id, occurred_at, question, similarity_threshold, grounding)
                        VALUES (:eventId, :conversationId, :occurredAt, :question, :similarityThreshold, :grounding)
                        ON CONFLICT (event_id) DO NOTHING
                        RETURNING id
                        """)
                .param("eventId", chatTurn.eventId())
                .param("conversationId", chatTurn.conversationId())
                .param("occurredAt", Timestamp.from(chatTurn.occurredAt()))
                .param("question", chatTurn.question())
                .param("similarityThreshold", chatTurn.similarityThreshold())
                .param("grounding", Grounding.of(chatTurn.ragHits(), chatTurn.similarityThreshold()).name())
                .query(Long.class)
                .optional();

        if (ragTurnId.isEmpty()) {
            return;
        }

        for (RAGHit ragHit : chatTurn.ragHits()) {
            jdbcClient.sql("""
                            INSERT INTO rag_hit (rag_turn_id, vector_store_id, file_name, page_number, score)
                            VALUES (:ragTurnId, :vectorStoreId, :fileName, :pageNumber, :score)
                            """)
                    .param("ragTurnId", ragTurnId.get())
                    .param("vectorStoreId", ragHit.id())
                    .param("fileName", ragHit.fileName())
                    .param("pageNumber", ragHit.pageNumber())
                    .param("score", ragHit.score())
                    .update();
        }
    }
}
