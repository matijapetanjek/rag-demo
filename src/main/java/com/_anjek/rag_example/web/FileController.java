package com._anjek.rag_example.web;

import com._anjek.rag_example.metadata.FileMetadataService;
import com._anjek.rag_example.service.DocumentIndexerService;
import com._anjek.rag_example.service.FileStorageService;
import com._anjek.rag_example.storage.StoredFile;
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

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/api/documents")
public class FileController {

	private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
			"pdf", "txt", "md", "doc", "docx", "png", "jpg", "jpeg", "gif", "webp");

	private final DocumentIndexerService documentIndexerService;
	private final FileStorageService fileStorageService;
	private final FileMetadataService fileMetadataService;

	public FileController(
			DocumentIndexerService documentIndexerService,
			FileStorageService fileStorageService,
			FileMetadataService fileMetadataService) {
		this.documentIndexerService = documentIndexerService;
		this.fileStorageService = fileStorageService;
		this.fileMetadataService = fileMetadataService;
	}

	@PostMapping(consumes = "multipart/form-data")
	public ResponseEntity<DocumentUploadResponse> upload(@RequestParam("files") List<MultipartFile> files)
			throws IOException {

		List<DocumentUploadResponse.UploadedDocument> uploaded = new ArrayList<>();
		List<DocumentUploadResponse.RejectedDocument> rejected = new ArrayList<>();
		Set<StoredFile>  storedFiles = new HashSet<>();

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
			storedFiles.add(stored);
			fileMetadataService.create(stored);

			uploaded.add(new DocumentUploadResponse.UploadedDocument(
					stored.originalFilename(), stored.storedFilename(), stored.contentType(), stored.size()));
		}

		documentIndexerService.loadDocuments(storedFiles);

		return ResponseEntity.ok(new DocumentUploadResponse(uploaded, rejected));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		boolean deleted = fileMetadataService.deleteById(id);
		return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
	}

	@GetMapping
	public ResponseEntity<FileMetadataPageResponse> list(Pageable pageable) {
		return ResponseEntity.ok(FileMetadataPageResponse.from(fileMetadataService.list(pageable)));
	}

	private boolean hasAllowedExtension(String filename) {
		if (filename == null || !filename.contains(".")) {
			return false;
		}
		String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
		return ALLOWED_EXTENSIONS.contains(extension);
	}
}