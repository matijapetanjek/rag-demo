package com.petanjek.rag_example.file.metadata;

import com.petanjek.rag_example.file.storage.StoredFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FileMetadataServiceTest {

	private final FileMetadataRepository repository = mock(FileMetadataRepository.class);
	private final FileMetadataService service = new FileMetadataService(repository);

	@Test
	void createsMetadataFromStoredFile(@TempDir Path tempDir) {
		Path path = tempDir.resolve("notes.txt");
		StoredFile storedFile = new StoredFile("notes.txt", "uuid__notes.txt", path, "text/plain", 11);
		FileMetadata saved = new FileMetadata(1L, "uuid__notes.txt", "notes.txt", "text/plain", 11L, null, path.toString(), VectorizationStatus.IN_PROGRESS);
		when(repository.save(any())).thenReturn(saved);

		FileMetadata result = service.create(storedFile);

		assertSame(saved, result);
		verify(repository).save(argThatMatches(storedFile));
	}

	private FileMetadata argThatMatches(StoredFile storedFile) {
		return org.mockito.ArgumentMatchers.argThat(metadata ->
				metadata.id() == null
						&& metadata.originalFilename().equals(storedFile.originalFilename())
						&& metadata.fileType().equals(storedFile.contentType())
						&& metadata.fileSize() == storedFile.size()
						&& metadata.absolutePath().equals(storedFile.path().toString())
						&& metadata.createdAt() != null
						&& metadata.vectorizationStatus() == VectorizationStatus.IN_PROGRESS);
	}

	@Test
	void listsMetadataPage() {
		Pageable pageable = Pageable.ofSize(10);
		Page<FileMetadata> page = new PageImpl<>(List.of());
		when(repository.findAll(pageable)).thenReturn(page);

		Page<FileMetadata> result = service.list(pageable);

		assertSame(page, result);
	}

	@Test
	void deletesFileFromDiskAndMetadataRowWhenFileExists() throws IOException {
		Path path = Files.createTempFile("file-metadata-service-test", ".txt");
		FileMetadata metadata = new FileMetadata(1L, "uuid__notes.txt", "notes.txt", "text/plain", 11L, null, path.toString(), VectorizationStatus.IN_PROGRESS);
		when(repository.findById(1L)).thenReturn(Optional.of(metadata));

		FileMetadata deleted = service.deleteById(1L);

		assertSame(metadata, deleted);
		assertFalse(Files.exists(path));
		verify(repository).deleteById(1L);
	}

	@Test
	void deletesMetadataRowEvenWhenFileMissingFromDisk() {
		Path path = Path.of("/nonexistent/path/does-not-exist.txt");
		FileMetadata metadata = new FileMetadata(1L, "uuid__notes.txt", "notes.txt", "text/plain", 11L, null, path.toString(), VectorizationStatus.IN_PROGRESS);
		when(repository.findById(1L)).thenReturn(Optional.of(metadata));

		FileMetadata deleted = service.deleteById(1L);

		assertSame(metadata, deleted);
		verify(repository).deleteById(1L);
	}

	@Test
	void returnsNullWithoutDeletingWhenMetadataNotFound() {
		when(repository.findById(1L)).thenReturn(Optional.empty());

		FileMetadata deleted = service.deleteById(1L);

		assertNull(deleted);
		verify(repository, never()).deleteById(any());
	}
}