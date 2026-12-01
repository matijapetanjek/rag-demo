package com.petanjek.rag_example.kafka.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

/**
 * @author Matija Petanjek
 */
@Configuration
public class KafkaTopicsConfig {

    public static final String CONVERSATION_MESSAGES_TOPIC = "conversation-messages";

    @Bean
    public NewTopic conversationMessagesTopic() {
        return TopicBuilder.name(CONVERSATION_MESSAGES_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}