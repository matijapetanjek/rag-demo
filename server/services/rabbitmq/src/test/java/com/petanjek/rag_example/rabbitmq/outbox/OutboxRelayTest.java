package com.petanjek.rag_example.rabbitmq.outbox;

import com.petanjek.rag_example.rabbitmq.publisher.RabbitMQPublisher;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxRelayTest {

    private final OutboxMessageRepository outboxMessageRepository = mock(OutboxMessageRepository.class);
    private final RabbitMQPublisher rabbitMQPublisher = mock(RabbitMQPublisher.class);
    private final OutboxRelay outboxRelay = new OutboxRelay(outboxMessageRepository, rabbitMQPublisher);

    private final OutboxMessage firstOutboxMessage = new OutboxMessage(1L, "file", "file.ingest", "/a.pdf", Instant.now());
    private final OutboxMessage secondOutboxMessage = new OutboxMessage(2L, "file", "file.ingest", "/b.pdf", Instant.now());

    @Test
    void publishesAndDeletesMessagesInOrder() {
        when(outboxMessageRepository.findTop100ByOrderByIdAsc())
                .thenReturn(List.of(firstOutboxMessage, secondOutboxMessage));

        outboxRelay.relay();

        verify(rabbitMQPublisher).publish("file", "file.ingest", "/a.pdf");
        verify(rabbitMQPublisher).publish("file", "file.ingest", "/b.pdf");
        verify(outboxMessageRepository).delete(firstOutboxMessage);
        verify(outboxMessageRepository).delete(secondOutboxMessage);
    }

    @Test
    void keepsMessageAndStopsWhenPublishFails() {
        when(outboxMessageRepository.findTop100ByOrderByIdAsc())
                .thenReturn(List.of(firstOutboxMessage, secondOutboxMessage));
        doThrow(new IllegalStateException("broker down"))
                .when(rabbitMQPublisher).publish("file", "file.ingest", "/a.pdf");

        outboxRelay.relay();

        verify(outboxMessageRepository, never()).delete(any());
        verify(rabbitMQPublisher, never()).publish("file", "file.ingest", "/b.pdf");
    }
}
