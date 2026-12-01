package com.petanjek.rag_example.kafka.producer.outbox;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("kafka_outbox_message")
public record KafkaOutboxMessage(
        @Id Long id,
        String topic,
        String messageKey,
        String payload,
        Instant createdAt) {
}
