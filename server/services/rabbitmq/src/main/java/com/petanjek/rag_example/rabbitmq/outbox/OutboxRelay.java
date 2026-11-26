package com.petanjek.rag_example.rabbitmq.outbox;

import com.petanjek.rag_example.rabbitmq.publisher.RabbitMQPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxMessageRepository outboxMessageRepository;
    private final RabbitMQPublisher rabbitMQPublisher;

    public OutboxRelay(OutboxMessageRepository outboxMessageRepository, RabbitMQPublisher rabbitMQPublisher) {
        this.outboxMessageRepository = outboxMessageRepository;
        this.rabbitMQPublisher = rabbitMQPublisher;
    }

    @Scheduled(fixedDelay = 1000)
    public void relay() {
        for (OutboxMessage outboxMessage : outboxMessageRepository.findTop100ByOrderByIdAsc()) {
            try {
                rabbitMQPublisher.publish(
                        outboxMessage.exchangeName(), outboxMessage.routingKey(), outboxMessage.payload());
            } catch (RuntimeException runtimeException) {
                log.warn("Outbox relay failed to publish message {}, will retry", outboxMessage.id(), runtimeException);
                return;
            }
            outboxMessageRepository.delete(outboxMessage);
        }
    }
}
