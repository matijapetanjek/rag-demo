package com.petanjek.rag_example.chat;

import com.petanjek.rag_example.conversation.ConversationService;
import com.petanjek.rag_example.kafka.config.KafkaTopicsConfig;
import com.petanjek.rag_example.kafka.producer.outbox.PublishToOutbox;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
public class ChatTurnRecorder {

    private final ConversationService conversationService;

    public ChatTurnRecorder(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    @Transactional
    @PublishToOutbox(topic = KafkaTopicsConfig.CONVERSATION_MESSAGES_TOPIC)
    public ChatTurn record(UUID conversationId, String question, String answer) {
        conversationService.update(conversationId, question, answer);
        return ChatTurn.of(conversationId, question, answer);
    }
}