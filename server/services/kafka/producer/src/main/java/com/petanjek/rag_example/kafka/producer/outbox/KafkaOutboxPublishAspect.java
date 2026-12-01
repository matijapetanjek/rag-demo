package com.petanjek.rag_example.kafka.producer.outbox;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;

@Aspect
@Component
public class KafkaOutboxPublishAspect {

    private final KafkaOutboxMessageRepository kafkaOutboxMessageRepository;
    private final JsonMapper jsonMapper;

    public KafkaOutboxPublishAspect(KafkaOutboxMessageRepository kafkaOutboxMessageRepository, JsonMapper jsonMapper) {
        this.kafkaOutboxMessageRepository = kafkaOutboxMessageRepository;
        this.jsonMapper = jsonMapper;
    }

    @Before("@annotation(publishToOutbox)")
    public void requireTransactionAndEventReturnType(JoinPoint joinPoint, PublishToOutbox publishToOutbox) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        if (!Event.class.isAssignableFrom(methodSignature.getReturnType())) {
            throw new IllegalStateException(methodSignature.toShortString()
                    + " is annotated with @PublishToOutbox and must return an " + Event.class.getSimpleName());
        }
        if (!TransactionSynchronizationManager.isActualTransactionActive()) {
            throw new IllegalStateException(methodSignature.toShortString()
                    + " is annotated with @PublishToOutbox and must run inside a transaction");
        }
    }

    @AfterReturning(pointcut = "@annotation(publishToOutbox)", returning = "event")
    public void storeInOutbox(JoinPoint joinPoint, PublishToOutbox publishToOutbox, Event event) {
        if (event == null) {
            throw new IllegalStateException(joinPoint.getSignature().toShortString()
                    + " is annotated with @PublishToOutbox and returned null");
        }
        kafkaOutboxMessageRepository.save(new KafkaOutboxMessage(
                null, publishToOutbox.topic(), event.key(), jsonMapper.writeValueAsString(event),
                Instant.now()));
    }
}
