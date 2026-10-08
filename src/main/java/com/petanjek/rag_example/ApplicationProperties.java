package com.petanjek.rag_example;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app")
public record ApplicationProperties(Upload upload) {

	public record Upload(String dir) {
	}
}