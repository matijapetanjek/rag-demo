package com._anjek.rag_example.web;

import com._anjek.rag_example.storage.FileStorageService;
import com._anjek.rag_example.storage.StoredFile;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DocumentUploadController.class)
class DocumentUploadControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private FileStorageService fileStorageService;

	@Test
	void acceptsAllowedFileTypeAndStoresIt() throws Exception {
		MockMultipartFile file = new MockMultipartFile(
				"files", "notes.txt", "text/plain", "hello world".getBytes());

		when(fileStorageService.store(any())).thenReturn(
				new StoredFile("notes.txt", "uuid__notes.txt", "text/plain", 11));

		mockMvc.perform(multipart("/api/documents").file(file))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.uploaded.length()").value(1))
				.andExpect(jsonPath("$.uploaded[0].originalFilename").value("notes.txt"))
				.andExpect(jsonPath("$.uploaded[0].storedFilename").value("uuid__notes.txt"))
				.andExpect(jsonPath("$.rejected.length()").value(0));

		verify(fileStorageService).store(any());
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
	}
}
