package com.petanjek.rag_example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class RagExampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(RagExampleApplication.class, args);
	}

}