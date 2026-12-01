package com.petanjek.rag_example.kafka.producer.outbox;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface KafkaOutboxMessageRepository extends ListCrudRepository<KafkaOutboxMessage, Long> {

    List<KafkaOutboxMessage> findTop100ByOrderByIdAsc();
}
