package com.petanjek.rag_example.file.ingest;

import com.petanjek.rag_example.file.metadata.FileMetadataService;
import com.petanjek.rag_example.file.metadata.VectorizationStatus;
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
	private final FileMetadataService fileMetadataService;

	public FileIngestionListener(
			RabbitMQConsumer rabbitMQConsumer, VectoreStoreService vectoreStoreService,
			FileMetadataService fileMetadataService) {
		this.rabbitMQConsumer = rabbitMQConsumer;
		this.vectoreStoreService = vectoreStoreService;
		this.fileMetadataService = fileMetadataService;
	}

	@EventListener(ApplicationReadyEvent.class)
	void subscribe() {
		rabbitMQConsumer.subscribe(
			RabbitMQConstants.EXCHANGE_FILE,
			RabbitMQConstants.ROUTING_KEY_FILE_INGEST,
			RabbitMQConstants.QUEUE_FILE_INGEST,
			this::process,
			this::markFailed);
	}

	void process(String absolutePath) {
		log.info("Processing file {}", absolutePath);
		Path path = Path.of(absolutePath);
		vectoreStoreService.deleteDocument(path.getFileName().toString());
		vectoreStoreService.loadDocument(path);
		fileMetadataService.updateVectorizationStatus(absolutePath, VectorizationStatus.SUCCESS);
		log.info("Processed file {}", absolutePath);
	}

	void markFailed(String absolutePath) {
		log.error("Vectorization failed permanently for {}", absolutePath);
		fileMetadataService.updateVectorizationStatus(absolutePath, VectorizationStatus.FAILED);
	}
}