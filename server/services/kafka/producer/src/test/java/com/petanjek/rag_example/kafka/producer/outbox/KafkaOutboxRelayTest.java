package com.petanjek.rag_example.kafka.producer.outbox;

import org.junit.jupiter.api.Test;
import org.springframework.kafka.core.KafkaTemplate;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class KafkaOutboxRelayTest {

    private final KafkaOutboxMessageRepository kafkaOutboxMessageRepository = mock(KafkaOutboxMessageRepository.class);
    @SuppressWarnings("unchecked")
    private final KafkaTemplate<String, String> kafkaTemplate = mock(KafkaTemplate.class);
    private final KafkaOutboxRelay kafkaOutboxRelay = new KafkaOutboxRelay(kafkaOutboxMessageRepository, kafkaTemplate);

    private final KafkaOutboxMessage firstKafkaOutboxMessage =
            new KafkaOutboxMessage(1L, "chat.turns", "conversation-1", "{}", Instant.now());
    private final KafkaOutboxMessage secondKafkaOutboxMessage =
            new KafkaOutboxMessage(2L, "chat.turns", "conversation-2", "{}", Instant.now());

    @Test
    void publishesAndDeletesMessagesInOrder() {
        when(kafkaOutboxMessageRepository.findTop100ByOrderByIdAsc())
                .thenReturn(List.of(firstKafkaOutboxMessage, secondKafkaOutboxMessage));
        when(kafkaTemplate.send(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));

        kafkaOutboxRelay.relay();

        verify(kafkaTemplate).send("chat.turns", "conversation-1", "{}");
        verify(kafkaTemplate).send("chat.turns", "conversation-2", "{}");
        verify(kafkaOutboxMessageRepository).delete(firstKafkaOutboxMessage);
        verify(kafkaOutboxMessageRepository).delete(secondKafkaOutboxMessage);
    }

    @Test
    void keepsMessageAndStopsWhenBrokerRejectsSend() {
        when(kafkaOutboxMessageRepository.findTop100ByOrderByIdAsc())
                .thenReturn(List.of(firstKafkaOutboxMessage, secondKafkaOutboxMessage));
        when(kafkaTemplate.send("chat.turns", "conversation-1", "{}"))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("broker down")));

        kafkaOutboxRelay.relay();

        verify(kafkaOutboxMessageRepository, never()).delete(any());
        verify(kafkaTemplate, never()).send("chat.turns", "conversation-2", "{}");
    }
}
