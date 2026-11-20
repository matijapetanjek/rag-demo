package com.petanjek.rag_example.rabbitmq.config;

import com.petanjek.rag_example.rabbitmq.RabbitMQProperties;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

/**
 * @author Matija Petanjek
 */
@Configuration
public class RabbitMQConfig {

    @Bean
    ConnectionFactory connectionFactory(RabbitMQProperties properties) {
        ConnectionFactory connectionFactory = new ConnectionFactory();

        connectionFactory.setUsername(properties.username());
        connectionFactory.setPassword(properties.password());
        connectionFactory.setHost(properties.host());
        connectionFactory.setPort(properties.port());

        return connectionFactory;
    }

    @Bean
    Connection rabbitConnection(ConnectionFactory connectionFactory) throws IOException, TimeoutException {
        return connectionFactory.newConnection();
    }
}