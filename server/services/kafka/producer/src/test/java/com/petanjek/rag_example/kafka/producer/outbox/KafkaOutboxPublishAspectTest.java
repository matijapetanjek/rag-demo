package com.petanjek.rag_example.kafka.producer.outbox;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.TransactionDefinition;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class KafkaOutboxPublishAspectTest {

    private static final UUID EVENT_ID = UUID.fromString("0b9e0000-0000-0000-0000-000000000001");
    private static final UUID CONVERSATION_ID = UUID.fromString("5f1c0000-0000-0000-0000-000000000001");
    private static final Instant OCCURRED_AT = Instant.parse("2026-12-01T10:15:00Z");

    private final KafkaOutboxMessageRepository kafkaOutboxMessageRepository = mock(KafkaOutboxMessageRepository.class);
    private final SampleService sampleService = new SampleService();
    private final SampleService proxiedSampleService = proxy(sampleService);

    @AfterEach
    void clearTransaction() {
        TransactionSynchronizationManager.setActualTransactionActive(false);
    }

    @Test
    void storesReturnedEventAsJsonUnderItsKey() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        proxiedSampleService.recordTurn("hello");

        verify(kafkaOutboxMessageRepository).save(argThat(kafkaOutboxMessage ->
                kafkaOutboxMessage.topic().equals("chat.turns")
                        && kafkaOutboxMessage.messageKey().equals(CONVERSATION_ID.toString())
                        && kafkaOutboxMessage.payload().equals("{\"schemaVersion\":1,\"eventId\":\"" + EVENT_ID
                                + "\",\"conversationId\":\"" + CONVERSATION_ID
                                + "\",\"occurredAt\":\"2026-12-01T10:15:00Z\",\"answer\":\"hello\"}")));
    }

    @Test
    void doesNotStoreWhenMethodThrows() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        assertThrows(IllegalArgumentException.class, () -> proxiedSampleService.recordTurn(""));

        verify(kafkaOutboxMessageRepository, never()).save(any());
    }

    @Test
    void refusesNullEvent() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        assertThrows(IllegalStateException.class, proxiedSampleService::recordNothing);

        verify(kafkaOutboxMessageRepository, never()).save(any());
    }

    @Test
    void refusesMethodNotReturningEventBeforeRunningIt() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        assertThrows(IllegalStateException.class, proxiedSampleService::returnsString);

        assertFalse(sampleService.invoked);
        verify(kafkaOutboxMessageRepository, never()).save(any());
    }

    @Test
    void refusesToRunOutsideTransaction() {
        assertThrows(IllegalStateException.class, () -> proxiedSampleService.recordTurn("hello"));

        assertFalse(sampleService.invoked);
        verify(kafkaOutboxMessageRepository, never()).save(any());
    }

    @Test
    void transactionalOnSameMethodStartsBeforeOutboxCheck() {
        try (AnnotationConfigApplicationContext annotationConfigApplicationContext =
                     new AnnotationConfigApplicationContext(TransactionalConfiguration.class)) {
            TransactionalSampleService transactionalSampleService =
                    annotationConfigApplicationContext.getBean(TransactionalSampleService.class);

            transactionalSampleService.recordTurn();

            verify(annotationConfigApplicationContext.getBean(KafkaOutboxMessageRepository.class)).save(any());
        }
    }

    private SampleService proxy(SampleService target) {
        AspectJProxyFactory aspectJProxyFactory = new AspectJProxyFactory(target);
        aspectJProxyFactory.setProxyTargetClass(true);
        aspectJProxyFactory.addAspect(new KafkaOutboxPublishAspect(kafkaOutboxMessageRepository, new JsonMapper()));
        return aspectJProxyFactory.getProxy();
    }

    public record SampleEvent(int schemaVersion, UUID eventId, UUID conversationId, Instant occurredAt, String answer)
            implements Event {

        @Override
        public String key() {
            return conversationId.toString();
        }
    }

    static class SampleService {

        boolean invoked;

        @PublishToOutbox(topic = "chat.turns")
        public SampleEvent recordTurn(String answer) {
            invoked = true;
            if (answer.isEmpty()) {
                throw new IllegalArgumentException("empty answer");
            }
            return new SampleEvent(1, EVENT_ID, CONVERSATION_ID, OCCURRED_AT, answer);
        }

        @PublishToOutbox(topic = "chat.turns")
        public SampleEvent recordNothing() {
            return null;
        }

        @PublishToOutbox(topic = "chat.turns")
        public String returnsString() {
            invoked = true;
            return "not an event";
        }
    }

    static class TransactionalSampleService {

        @Transactional
        @PublishToOutbox(topic = "chat.turns")
        public SampleEvent recordTurn() {
            return new SampleEvent(1, EVENT_ID, CONVERSATION_ID, OCCURRED_AT, "hello");
        }
    }

    @Configuration
    @EnableAspectJAutoProxy(proxyTargetClass = true)
    @EnableTransactionManagement(proxyTargetClass = true)
    static class TransactionalConfiguration {

        @Bean
        KafkaOutboxMessageRepository kafkaOutboxMessageRepository() {
            return mock(KafkaOutboxMessageRepository.class);
        }

        @Bean
        KafkaOutboxPublishAspect kafkaOutboxPublishAspect(KafkaOutboxMessageRepository kafkaOutboxMessageRepository) {
            return new KafkaOutboxPublishAspect(kafkaOutboxMessageRepository, new JsonMapper());
        }

        @Bean
        TransactionalSampleService transactionalSampleService() {
            return new TransactionalSampleService();
        }

        @Bean
        PlatformTransactionManager platformTransactionManager() {
            return new NoOpTransactionManager();
        }
    }

    static class NoOpTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition transactionDefinition) {
        }

        @Override
        protected void doCommit(DefaultTransactionStatus defaultTransactionStatus) {
        }

        @Override
        protected void doRollback(DefaultTransactionStatus defaultTransactionStatus) {
        }
    }
}
