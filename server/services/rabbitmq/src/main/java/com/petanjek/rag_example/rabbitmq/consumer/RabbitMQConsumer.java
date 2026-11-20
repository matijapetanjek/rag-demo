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
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author Matija Petanjek
 */
@Service
public class RabbitMQConsumer {

    private static final int DELIVERY_LIMIT = 5;

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConsumer.class);

    private final Connection connection;

    public RabbitMQConsumer(Connection connection) {
        this.connection = connection;
    }

    /**
     * Declares a durable direct exchange and a durable quorum queue bound to it, then subscribes to the queue.
     * All instances share the queue (competing consumers).
     * Each message is acked after the handler succeeds; on failure it is requeued. After {@link #DELIVERY_LIMIT}
     * deliveries the broker dead-letters it to {@code <exchange>.dlx}, which routes it to {@code <queue>.dlq}.
     */
    public void subscribe(String exchangeName, String routingKey, String queueName, Consumer<String> handler) {
        try {
            Channel channel = connection.createChannel();

            String dlxName = exchangeName + ".dlx";

            setupDLQ(channel, routingKey, queueName + ".dlq", dlxName);
            setupQueue(channel, dlxName, exchangeName, queueName, routingKey);

            channel.basicConsume(
                queueName, false,
                (consumerTag, delivery) -> {
                    long deliveryTag = delivery.getEnvelope().getDeliveryTag();
                    String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                    try {
                        handler.accept(message);
                        channel.basicAck(deliveryTag, false);
                    } catch (RuntimeException e) {
                        Object deliveryCount = delivery.getProperties().getHeaders() == null
                            ? 0 : delivery.getProperties().getHeaders().getOrDefault("x-delivery-count", 0);
                        log.error("Failed to process message from {} (previous deliveries: {}): {}",
                            queueName, deliveryCount, message, e);
                        channel.basicNack(deliveryTag, false, true);
                    }
                },
                consumerTag -> log.warn("Consumer {} on queue {} was cancelled", consumerTag, queueName)
            );
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to subscribe to queue " + queueName, e);
        }
    }

    private void setupQueue(Channel channel, String dlxName, String exchangeName, String queueName, String routingKey)
            throws IOException {

        channel.exchangeDeclare(exchangeName, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(queueName, true, false, false, Map.of(
                "x-queue-type", "quorum",
                "x-delivery-limit", DELIVERY_LIMIT,
                "x-dead-letter-exchange", dlxName,
                "x-dead-letter-routing-key", routingKey));
        channel.queueBind(queueName, exchangeName, routingKey);
        channel.basicQos(1);
    }

    private void setupDLQ(Channel channel, String routingKey, String dlqName, String dlxName) throws IOException {
        channel.exchangeDeclare(dlxName, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(dlqName, true, false, false, null);
        channel.queueBind(dlqName, dlxName, routingKey);
    }
}