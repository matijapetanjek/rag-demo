package com.petanjek.rag_example.rabbitmq.outbox;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.Instant;

@Table("outbox_message")
public record OutboxMessage(
        @Id Long id,
        String exchangeName,
        String routingKey,
        String payload,
        Instant createdAt) {
}
