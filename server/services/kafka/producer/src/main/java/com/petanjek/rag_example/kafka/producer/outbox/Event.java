package com.petanjek.rag_example.kafka.producer.outbox;

import java.time.Instant;
import java.util.UUID;

public interface Event {

    UUID eventId();

    int schemaVersion();

    Instant occurredAt();

    String key();
}
