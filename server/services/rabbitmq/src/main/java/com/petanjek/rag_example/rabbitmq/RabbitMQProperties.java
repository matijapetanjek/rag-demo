package com.petanjek.rag_example.rabbitmq;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author Matija Petanjek
 */
@ConfigurationProperties(prefix = "app.rabbitmq")
public record RabbitMQProperties(String host, int port, String username, String password) {
}
