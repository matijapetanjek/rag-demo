package com.petanjek.rag_example;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.file")
public record FileProperties(Upload upload) {

	public record Upload(String dir) {
	}
}