package com.petanjek.rag_example.chat;

import com.petanjek.rag_example.analytics.ChatTurn;
import com.petanjek.rag_example.analytics.RAGHit;
import com.petanjek.rag_example.conversation.ConversationMessage;
import com.petanjek.rag_example.conversation.ConversationService;
import com.petanjek.rag_example.kafka.config.KafkaTopicsConfig;
import com.petanjek.rag_example.kafka.producer.outbox.PublishToOutbox;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Component
public class ChatTurnRecorder {

    private static final String FILE_NAME = "file_name";
    private static final String PAGE_NUMBER = "page_number";

    private final ConversationService conversationService;

    public ChatTurnRecorder(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @Transactional
    @PublishToOutbox(topic = KafkaTopicsConfig.CONVERSATION_MESSAGES_TOPIC)
    public ChatTurn record(
            UUID conversationId, String question, String answer, double similarityThreshold, List<Document> documents) {
        ConversationMessage conversationMessage = conversationService.update(conversationId, question, answer);
        List<RAGHit> ragHits = documents.stream().map(ChatTurnRecorder::toRAGHit).toList();
        return ChatTurn.of(conversationId, conversationMessage.id(), question, answer, similarityThreshold, ragHits);
    }

    private static RAGHit toRAGHit(Document document) {
        Map<String, Object> metadata = document.getMetadata();
        return new RAGHit(
                document.getId(),
                (String) metadata.get(FILE_NAME),
                (Integer) metadata.get(PAGE_NUMBER),
                document.getScore());
    }
}