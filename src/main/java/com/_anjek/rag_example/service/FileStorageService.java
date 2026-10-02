package com._anjek.rag_example.service;

import com._anjek.rag_example.ApplicationProperties;
import com._anjek.rag_example.storage.StoredFile;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
public class FileStorageService {

	private final Path uploadDir;

	public FileStorageService(ApplicationProperties properties) {
		this.uploadDir = Path.of(properties.upload().dir());
	}

	@PostConstruct
	void createUploadDirectory() {
		try {
			Files.createDirectories(uploadDir);
		} catch (IOException e) {
			throw new UncheckedIOException("Could not create upload directory: " + uploadDir, e);
		}
	}

	public StoredFile store(MultipartFile file) throws IOException {
		String originalFilename = sanitize(file.getOriginalFilename());
		String storedFilename = UUID.randomUUID() + "__" + originalFilename;

		try {
			Path path = uploadDir.resolve(storedFilename);
			file.transferTo(path);
			return new StoredFile(
					originalFilename, storedFilename, path.toAbsolutePath(), file.getContentType(), file.getSize());
		} catch (IOException e) {
			throw new UncheckedIOException("Failed to store file: " + originalFilename, e);
		}
	}

	private String sanitize(String filename) {
		String name = filename == null ? "file" : Path.of(filename).getFileName().toString();
		return name.replaceAll("[^a-zA-Z0-9._-]", "_");
	}
}