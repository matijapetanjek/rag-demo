package com.petanjek.rag_example.rabbitmq.publisher;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.MessageProperties;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeoutException;

/**
 * @author Matija Petanjek
 */
@Service
public class RabbitMQPublisher {

    private final Connection connection;

    public RabbitMQPublisher(Connection connection) {
        this.connection = connection;
    }

    public void publish(String exchangeName, String routingKey, String message) {
        try (Channel channel = connection.createChannel()) {
            channel.exchangeDeclare(exchangeName, BuiltinExchangeType.DIRECT, true);
            channel.basicPublish(exchangeName, routingKey, MessageProperties.PERSISTENT_TEXT_PLAIN,
                    message.getBytes(StandardCharsets.UTF_8));
        } catch (IOException | TimeoutException e) {
            throw new IllegalStateException("Failed to publish message to exchange " + exchangeName, e);
        }
    }
}
