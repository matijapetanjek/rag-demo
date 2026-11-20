package com.petanjek.rag_example.rabbitmq.consumer;

import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * @author Matija Petanjek
 */
@Service
public class RabbitMQConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConsumer.class);

    private final Connection connection;

    public RabbitMQConsumer(Connection connection) {
        this.connection = connection;
    }

    /**
     * Declares a durable direct exchange and a durable queue bound to it, then subscribes to the queue.
     * All instances share the queue (competing consumers).
     * Each message is acked after the handler succeeds; on failure it is rejected without requeue.
     */
    public void subscribe(String exchangeName, String routingKey, String queueName, Consumer<String> handler) {
        try {
            Channel channel = connection.createChannel();
            channel.exchangeDeclare(exchangeName, BuiltinExchangeType.DIRECT, true);
            channel.queueDeclare(queueName, true, false, false, null);
            channel.queueBind(queueName, exchangeName, routingKey);
            channel.basicQos(1);

            channel.basicConsume(
                queueName, false,
                (consumerTag, delivery) -> {
                    long deliveryTag = delivery.getEnvelope().getDeliveryTag();
                    String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    try {
                        handler.accept(message);
                        channel.basicAck(deliveryTag, false);
                    } catch (RuntimeException e) {
                        log.error("Failed to process message from {}: {}", queueName, message, e);
                        channel.basicNack(deliveryTag, false, false);
                    }
                },
                consumerTag -> log.warn("Consumer {} on queue {} was cancelled", consumerTag, queueName));
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to subscribe to queue " + queueName, e);
        }
    }
}