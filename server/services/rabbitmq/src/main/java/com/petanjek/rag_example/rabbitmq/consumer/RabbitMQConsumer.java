package com.petanjek.rag_example.rabbitmq.consumer;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.Delivery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author Matija Petanjek
 */
@Service
public class RabbitMQConsumer {

    private static final int MAX_RETRIES = 2;
    private static final int RETRY_DELAY_MILLIS = 5000;
    private static final String HEADER_X_RETRY_ATTEMPTS = "x-retry-attempts";

    private static final Logger log = LoggerFactory.getLogger(RabbitMQConsumer.class);

    private final Connection connection;

    public RabbitMQConsumer(Connection connection) {
        this.connection = connection;
    }

    public void subscribe(
            String exchangeName, String routingKey, String queueName, Consumer<String> handler,
            Consumer<String> onRetriesExhausted) {
        try {
            Channel channel = connection.createChannel();

            String dlxName = exchangeName + ".dlx";
            String retryExchangeName = exchangeName + ".retry";

            setupFinalDLQ(channel, routingKey, queueName + ".dlq", dlxName);
            setupRetryDLQ(channel, retryExchangeName, queueName + ".retry", exchangeName, routingKey);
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
                        AMQP.BasicProperties basicProperties = delivery.getProperties();

                        Map<String, Object> headers = basicProperties.getHeaders() == null
                            ? new HashMap<>() : new HashMap<>(basicProperties.getHeaders());

                        int retryAttempt = (int) headers.getOrDefault(HEADER_X_RETRY_ATTEMPTS, 0);

                        log.error("Failed to process message from {} (retry {}/{}): {}",
                                queueName, retryAttempt, MAX_RETRIES, message, e);

                        requeueIfLTMaxRetries(
                            channel, delivery, deliveryTag, retryAttempt, headers, retryExchangeName, routingKey,
                            basicProperties, message, onRetriesExhausted);
                    }
                },
                consumerTag -> log.warn("Consumer {} on queue {} was cancelled", consumerTag, queueName)
            );
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to subscribe to queue " + queueName, e);
        }
    }

    private void requeueIfLTMaxRetries(
            Channel channel, Delivery delivery, long deliveryTag, int retryAttempt, Map<String, Object> headers,
            String retryExchangeName, String routingKey, AMQP.BasicProperties basicProperties, String message,
            Consumer<String> onRetriesExhausted)
        throws IOException {

        if (retryAttempt >= MAX_RETRIES) {
            channel.basicNack(deliveryTag, false, false);
            onRetriesExhausted.accept(message);
            return;
        }

        headers.put(HEADER_X_RETRY_ATTEMPTS, retryAttempt + 1);

        channel.basicPublish(
                retryExchangeName, routingKey, basicProperties.builder().headers(headers).build(),
                delivery.getBody());

        channel.basicAck(deliveryTag, false);
    }

    private void setupQueue(Channel channel, String dlxName, String exchangeName, String queueName, String routingKey)
            throws IOException {

        channel.exchangeDeclare(exchangeName, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(queueName, true, false, false, Map.of(
                "x-queue-type", "quorum",
                "x-dead-letter-exchange", dlxName,
                "x-dead-letter-routing-key", routingKey));
        channel.queueBind(queueName, exchangeName, routingKey);
        channel.basicQos(1);
    }

    private void setupFinalDLQ(Channel channel, String routingKey, String dlqName, String dlxName) throws IOException {
        channel.exchangeDeclare(dlxName, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(dlqName, true, false, false, null);
        channel.queueBind(dlqName, dlxName, routingKey);
    }

    private void setupRetryDLQ(
            Channel channel, String retryExchangeName, String retryQueueName, String queueExchangeName, String routingKey)
        throws IOException {

        channel.exchangeDeclare(retryExchangeName, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(retryQueueName, true, false, false, Map.of(
                "x-queue-type", "classic",
                "x-message-ttl", RETRY_DELAY_MILLIS,
                "x-dead-letter-exchange", queueExchangeName,
                "x-dead-letter-routing-key", routingKey));
        channel.queueBind(retryQueueName, retryExchangeName, routingKey);
    }
}