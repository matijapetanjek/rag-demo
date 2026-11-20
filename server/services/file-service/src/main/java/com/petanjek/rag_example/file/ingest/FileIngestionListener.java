package com.petanjek.rag_example.file.ingest;

import com.petanjek.rag_example.file.vectore.store.VectoreStoreService;
import com.petanjek.rag_example.rabbitmq.constants.RabbitMQConstants;
import com.petanjek.rag_example.rabbitmq.consumer.RabbitMQConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.nio.file.Path;

/**
 * Consumes stored file paths from the ingest work queue and loads them into the vector store.
 */
@Component
public class FileIngestionListener {

	private static final Logger log = LoggerFactory.getLogger(FileIngestionListener.class);

	private final RabbitMQConsumer rabbitMQConsumer;
	private final VectoreStoreService vectoreStoreService;

	public FileIngestionListener(RabbitMQConsumer rabbitMQConsumer, VectoreStoreService vectoreStoreService) {
		this.rabbitMQConsumer = rabbitMQConsumer;
		this.vectoreStoreService = vectoreStoreService;
	}

	@EventListener(ApplicationReadyEvent.class)
	void subscribe() {
		rabbitMQConsumer.subscribe(
				RabbitMQConstants.EXCHANGE_FILE,
				RabbitMQConstants.ROUTING_KEY_FILE_INGEST,
				RabbitMQConstants.QUEUE_FILE_INGEST,
				this::process);
	}

	void process(String path) {
		log.info("Processing file {}", path);
		vectoreStoreService.loadDocument(Path.of(path));
		log.info("Processed file {}", path);
	}
}