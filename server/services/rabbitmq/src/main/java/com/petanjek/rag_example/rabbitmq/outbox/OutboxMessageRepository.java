package com.petanjek.rag_example.rabbitmq.outbox;

import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface OutboxMessageRepository extends ListCrudRepository<OutboxMessage, Long> {

    List<OutboxMessage> findTop100ByOrderByIdAsc();
}
