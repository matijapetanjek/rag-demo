package com.petanjek.rag_example.file.metadata;

import com.petanjek.rag_example.file.storage.StoredFile;
import com.petanjek.rag_example.rabbitmq.constants.RabbitMQConstants;
import com.petanjek.rag_example.rabbitmq.outbox.PublishToOutbox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

@Service
public class FileMetadataService {

	private static final Logger log = LoggerFactory.getLogger(FileMetadataService.class);

	private final FileMetadataRepository repository;

	public FileMetadataService(FileMetadataRepository repository) {
		this.repository = repository;
	}

	@PublishToOutbox(
			exchange = RabbitMQConstants.EXCHANGE_FILE,
			routingKey = RabbitMQConstants.ROUTING_KEY_FILE_INGEST,
			payload = "#result.absolutePath()")
	public FileMetadata create(StoredFile storedFile) {
		FileMetadata metadata = new FileMetadata(
				null,
				storedFile.storedFilename(),
				storedFile.originalFilename(),
				storedFile.contentType(),
				storedFile.size(),
				Instant.now(),
				storedFile.path().toString(),
				VectorizationStatus.IN_PROGRESS);
		return repository.save(metadata);
	}

	public Optional<FileMetadata> findById(Long id) {
		return repository.findById(id);
	}

	@PublishToOutbox(
			exchange = RabbitMQConstants.EXCHANGE_FILE,
			routingKey = RabbitMQConstants.ROUTING_KEY_FILE_INGEST,
			payload = "#absolutePath")
	public void retryVectorization(String absolutePath) {
		updateVectorizationStatus(absolutePath, VectorizationStatus.IN_PROGRESS);
	}

	public void updateVectorizationStatus(String absolutePath, VectorizationStatus status) {
		if (repository.updateVectorizationStatus(absolutePath, status.name()) == 0) {
			log.warn("No file metadata for {} (deleted meanwhile?), status {} not saved", absolutePath, status);
		}
	}

	public Page<FileMetadata> list(Pageable pageable) {
		return repository.findAll(pageable);
	}

	public FileMetadata deleteById(Long id) {
		Optional<FileMetadata> metadata = repository.findById(id);
		if (metadata.isEmpty()) {
			log.info("File with ID {} not found", id);
			return null;
		}

		FileMetadata fileMetadata = metadata.get();

		deleteFromDisk(fileMetadata);
		repository.deleteById(id);

		return fileMetadata;
	}

	private void deleteFromDisk(FileMetadata metadata) {
		try {
			boolean deleted = Files.deleteIfExists(Path.of(metadata.absolutePath()));
			if (!deleted) {
				log.warn("File not found on disk, removing metadata anyway: {}", metadata.absolutePath());
			}
		} catch (IOException e) {
			log.warn("Failed to delete file from disk, removing metadata anyway: {}", metadata.absolutePath(), e);
		}
	}
}