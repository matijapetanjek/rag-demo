package com.petanjek.rag_example.kafka.producer.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;

@Component
@EnableScheduling
public class KafkaOutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(KafkaOutboxRelay.class);

    private final KafkaOutboxMessageRepository kafkaOutboxMessageRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaOutboxRelay(
            KafkaOutboxMessageRepository kafkaOutboxMessageRepository, KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaOutboxMessageRepository = kafkaOutboxMessageRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 1000)
    public void relay() {
        for (KafkaOutboxMessage kafkaOutboxMessage : kafkaOutboxMessageRepository.findTop100ByOrderByIdAsc()) {
            try {
                kafkaTemplate.send(
                        kafkaOutboxMessage.topic(), kafkaOutboxMessage.messageKey(), kafkaOutboxMessage.payload())
                        .get();
            } catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
                return;
            } catch (ExecutionException | RuntimeException exception) {
                log.warn("Kafka outbox relay failed to publish message {}, will retry",
                        kafkaOutboxMessage.id(), exception);
                return;
            }
            kafkaOutboxMessageRepository.delete(kafkaOutboxMessage);
        }
    }
}
