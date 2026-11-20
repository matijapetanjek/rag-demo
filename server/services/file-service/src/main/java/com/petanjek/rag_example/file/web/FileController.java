package com.petanjek.rag_example.file.web;

import com.petanjek.rag_example.file.metadata.FileMetadata;
import com.petanjek.rag_example.file.metadata.FileMetadataService;
import com.petanjek.rag_example.file.metadata.VectorizationStatus;
import com.petanjek.rag_example.file.vectore.store.VectoreStoreService;
import com.petanjek.rag_example.file.storage.FileStorageService;
import com.petanjek.rag_example.file.storage.StoredFile;
import com.petanjek.rag_example.file.web.dto.DocumentUploadResponse;
import com.petanjek.rag_example.file.web.dto.FileMetadataPageResponse;
import com.petanjek.rag_example.rabbitmq.constants.RabbitMQConstants;
import com.petanjek.rag_example.rabbitmq.publisher.RabbitMQPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@RestController
@RequestMapping("/api/documents")
public class FileController {

	private static final Logger log = LoggerFactory.getLogger(FileController.class);

	private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
			"pdf", "txt", "md", "doc", "docx", "png", "jpg", "jpeg", "gif", "webp");

	private final VectoreStoreService vectoreStoreService;
	private final FileStorageService fileStorageService;
	private final FileMetadataService fileMetadataService;
	private final RabbitMQPublisher rabbitMQPublisher;

	public FileController(
			VectoreStoreService vectoreStoreService,
			FileStorageService fileStorageService,
			FileMetadataService fileMetadataService,
			RabbitMQPublisher rabbitMQPublisher) {
		this.vectoreStoreService = vectoreStoreService;
		this.fileStorageService = fileStorageService;
		this.fileMetadataService = fileMetadataService;
		this.rabbitMQPublisher = rabbitMQPublisher;
	}

	@PostMapping(consumes = "multipart/form-data")
	public ResponseEntity<DocumentUploadResponse> upload(@RequestParam("files") List<MultipartFile> files) {

		log.info("Received {} files to process", files.size());

		List<DocumentUploadResponse.UploadedDocument> uploaded = new ArrayList<>();
		List<DocumentUploadResponse.RejectedDocument> rejected = new ArrayList<>();

		for (MultipartFile file : files) {
			String filename = file.getOriginalFilename();

			if (file.isEmpty()) {
				rejected.add(new DocumentUploadResponse.RejectedDocument(filename, "File is empty"));
				continue;
			}

			if (!hasAllowedExtension(filename)) {
				rejected.add(new DocumentUploadResponse.RejectedDocument(filename, "File type not accepted"));
				continue;
			}

			StoredFile stored = fileStorageService.store(file);
			fileMetadataService.create(stored);
			publishIngest(stored.path().toString());

			uploaded.add(new DocumentUploadResponse.UploadedDocument(
					stored.originalFilename(), stored.storedFilename(), stored.contentType(), stored.size()));
		}

		return ResponseEntity.ok(new DocumentUploadResponse(uploaded, rejected));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		log.info("Deleting file with ID: {}", id);
		FileMetadata fileMetadata = fileMetadataService.deleteById(id);

		if(fileMetadata == null) {
			return ResponseEntity.notFound().build();
		}
		vectoreStoreService.deleteDocument(fileMetadata.filename());
		return ResponseEntity.noContent().build();
	}

	@PostMapping("/{id}/vectorize")
	public ResponseEntity<Void> retryVectorization(@PathVariable Long id) {
		Optional<FileMetadata> fileMetadata = fileMetadataService.findById(id);

		if (fileMetadata.isEmpty()) {
			return ResponseEntity.notFound().build();
		}
		String path = fileMetadata.get().absolutePath();
		log.info("Retrying vectorization of file with ID: {}", id);
		fileMetadataService.updateVectorizationStatus(path, VectorizationStatus.IN_PROGRESS);
		publishIngest(path);
		return ResponseEntity.accepted().build();
	}

	@GetMapping
	public ResponseEntity<FileMetadataPageResponse> list(Pageable pageable) {
		return ResponseEntity.ok(FileMetadataPageResponse.from(fileMetadataService.list(pageable)));
	}

	private void publishIngest(String path) {
		try {
			rabbitMQPublisher.publish(
					RabbitMQConstants.EXCHANGE_FILE, RabbitMQConstants.ROUTING_KEY_FILE_INGEST, path);
		} catch (RuntimeException runtimeException) {
			log.error("Failed to queue {} for vectorization", path, runtimeException);
			fileMetadataService.updateVectorizationStatus(path, VectorizationStatus.FAILED);
		}
	}

	private boolean hasAllowedExtension(String filename) {
		if (filename == null || !filename.contains(".")) {
			return false;
		}
		String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
		return ALLOWED_EXTENSIONS.contains(extension);
	}
}