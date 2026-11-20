package com.petanjek.rag_example.file.web;

import com.petanjek.rag_example.file.metadata.FileMetadata;
import com.petanjek.rag_example.file.metadata.FileMetadataService;
import com.petanjek.rag_example.file.vectore.store.VectoreStoreService;
import com.petanjek.rag_example.file.storage.FileStorageService;
import com.petanjek.rag_example.file.storage.StoredFile;
import com.petanjek.rag_example.rabbitmq.constants.RabbitMQConstants;
import com.petanjek.rag_example.rabbitmq.publisher.RabbitMQPublisher;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FileController.class)
class FileControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private FileStorageService fileStorageService;

	@MockitoBean
	private VectoreStoreService vectoreStoreService;

	@MockitoBean
	private FileMetadataService fileMetadataService;

	@MockitoBean
	private RabbitMQPublisher rabbitMQPublisher;

	@Test
	void acceptsAllowedFileTypeAndStoresIt() throws Exception {
		MockMultipartFile file = new MockMultipartFile(
				"files", "notes.txt", "text/plain", "hello world".getBytes());
		StoredFile stored = new StoredFile(
				"notes.txt", "uuid__notes.txt", Path.of("/tmp/uuid__notes.txt"), "text/plain", 11);

		when(fileStorageService.store(any())).thenReturn(stored);

		mockMvc.perform(multipart("/api/documents").file(file))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.uploaded.length()").value(1))
				.andExpect(jsonPath("$.uploaded[0].originalFilename").value("notes.txt"))
				.andExpect(jsonPath("$.uploaded[0].storedFilename").value("uuid__notes.txt"))
				.andExpect(jsonPath("$.rejected.length()").value(0));

		verify(fileStorageService).store(any());
		verify(fileMetadataService).create(stored);
		verify(rabbitMQPublisher).publish(
				RabbitMQConstants.EXCHANGE_FILE, RabbitMQConstants.ROUTING_KEY_FILE_INGEST, "/tmp/uuid__notes.txt");
	}

	@Test
	void rejectsDisallowedFileTypeWithoutStoringIt() throws Exception {
		MockMultipartFile file = new MockMultipartFile(
				"files", "malware.exe", "application/octet-stream", "content".getBytes());

		mockMvc.perform(multipart("/api/documents").file(file))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.uploaded.length()").value(0))
				.andExpect(jsonPath("$.rejected.length()").value(1))
				.andExpect(jsonPath("$.rejected[0].originalFilename").value("malware.exe"))
				.andExpect(jsonPath("$.rejected[0].reason").value("File type not accepted"));

		verifyNoMoreInteractions(fileStorageService);
		verifyNoMoreInteractions(fileMetadataService);
		verifyNoMoreInteractions(rabbitMQPublisher);
	}

	@Test
	void deletesExistingFileMetadata() throws Exception {
		when(fileMetadataService.deleteById(1L)).thenReturn(new FileMetadata(
				1L, "uuid__notes.txt", "notes.txt", "text/plain", 11L, null, "/tmp/uuid__notes.txt"));

		mockMvc.perform(delete("/api/documents/1"))
				.andExpect(status().isNoContent());

		verify(fileMetadataService).deleteById(1L);
		verify(vectoreStoreService).deleteDocument("uuid__notes.txt");
	}

	@Test
	void returnsNotFoundWhenDeletingUnknownFileMetadata() throws Exception {
		when(fileMetadataService.deleteById(1L)).thenReturn(null);

		mockMvc.perform(delete("/api/documents/1"))
				.andExpect(status().isNotFound());

		verify(fileMetadataService).deleteById(1L);
	}

	@Test
	void listsFileMetadataAsPage() throws Exception {
		FileMetadata metadata = new FileMetadata(
				1L, "uuid__notes.txt", "notes.txt", "text/plain", 11L, Instant.parse("2026-01-01T00:00:00Z"), "/tmp/uuid__notes.txt");
		when(fileMetadataService.list(any())).thenReturn(
				new PageImpl<>(List.of(metadata), PageRequest.of(0, 20), 1));

		mockMvc.perform(get("/api/documents"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content.length()").value(1))
				.andExpect(jsonPath("$.content[0].id").value(1))
				.andExpect(jsonPath("$.content[0].originalFilename").value("notes.txt"))
				.andExpect(jsonPath("$.content[0].fileType").value("text/plain"))
				.andExpect(jsonPath("$.content[0].fileSize").value(11))
				.andExpect(jsonPath("$.totalElements").value(1));
	}
}