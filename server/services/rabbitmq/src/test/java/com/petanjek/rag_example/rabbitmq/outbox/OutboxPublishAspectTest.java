package com.petanjek.rag_example.rabbitmq.outbox;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class OutboxPublishAspectTest {

    private final OutboxMessageRepository outboxMessageRepository = mock(OutboxMessageRepository.class);
    private final SampleService sampleService = new SampleService();
    private final SampleService proxiedSampleService = proxy(sampleService);

    @AfterEach
    void clearTransaction() {
        TransactionSynchronizationManager.setActualTransactionActive(false);
    }

    @Test
    void storesPayloadFromReturnValue() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        assertEquals("/tmp/a.pdf", proxiedSampleService.create("a.pdf"));

        verify(outboxMessageRepository).save(argThat(outboxMessage ->
                outboxMessage.exchangeName().equals("file")
                        && outboxMessage.routingKey().equals("file.ingest")
                        && outboxMessage.payload().equals("/tmp/a.pdf")));
    }

    @Test
    void storesPayloadFromArgument() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        proxiedSampleService.markForVectorization("/tmp/b.pdf");

        verify(outboxMessageRepository).save(argThat(outboxMessage -> outboxMessage.payload().equals("/tmp/b.pdf")));
    }

    @Test
    void doesNotStoreWhenMethodThrows() {
        TransactionSynchronizationManager.setActualTransactionActive(true);

        assertThrows(IllegalArgumentException.class, () -> proxiedSampleService.create(""));

        verify(outboxMessageRepository, never()).save(any());
    }

    @Test
    void refusesToRunOutsideTransaction() {
        assertThrows(IllegalStateException.class, () -> proxiedSampleService.markForVectorization("/tmp/b.pdf"));

        assertFalse(sampleService.invoked);
        verify(outboxMessageRepository, never()).save(any());
    }

    private SampleService proxy(SampleService target) {
        AspectJProxyFactory aspectJProxyFactory = new AspectJProxyFactory(target);
        aspectJProxyFactory.setProxyTargetClass(true);
        aspectJProxyFactory.addAspect(new OutboxPublishAspect(outboxMessageRepository));
        return aspectJProxyFactory.getProxy();
    }

    static class SampleService {

        boolean invoked;

        @PublishToOutbox(exchange = "file", routingKey = "file.ingest", payload = "#result")
        public String create(String filename) {
            if (filename.isEmpty()) {
                throw new IllegalArgumentException("empty filename");
            }
            return "/tmp/" + filename;
        }

        @PublishToOutbox(exchange = "file", routingKey = "file.ingest", payload = "#absolutePath")
        public void markForVectorization(String absolutePath) {
            invoked = true;
        }
    }
}
