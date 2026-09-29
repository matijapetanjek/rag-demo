package com._anjek.rag_example.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.upload")
public record FileStorageProperties(String dir) {

	public FileStorageProperties {
		if (dir == null || dir.isBlank()) {
			dir = "uploads";
		}
	}
}
