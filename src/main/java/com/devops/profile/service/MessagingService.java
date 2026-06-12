package com.devops.profile.service;

import com.devops.profile.config.AppConfig;
import com.devops.profile.model.MessagingResult;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;

import java.nio.charset.StandardCharsets;
import java.time.Instant;

public final class MessagingService {
    private static volatile Connection connection;

    private MessagingService() {
    }

    public static MessagingResult check(AppConfig config) {
        String queueName = config.getRabbitmqQueue();
        try {
            Connection rabbitConnection = getConnection(config);
            try (Channel channel = rabbitConnection.createChannel()) {
                AMQP.Queue.DeclareOk declareOk = channel.queueDeclare(queueName, true, false, false, null);
                String payload = "devops-profile-healthcheck:" + Instant.now();
                AMQP.BasicProperties properties = new AMQP.BasicProperties.Builder()
                        .contentType("text/plain")
                        .deliveryMode(2)
                        .build();

                channel.basicPublish("", queueName, properties, payload.getBytes(StandardCharsets.UTF_8));
                GetResponse consumed = channel.basicGet(queueName, true);
                String event = consumed == null ? "PUBLISHED" : "PUBLISHED_AND_CONSUMED";
                return MessagingResult.up(
                        "RabbitMQ publish check succeeded.",
                        event,
                        queueName,
                        declareOk.getMessageCount()
                );
            }
        } catch (Exception exception) {
            shutdownBrokenConnection();
            return MessagingResult.down(exception.getClass().getSimpleName() + ": " + safeMessage(exception.getMessage()), queueName);
        }
    }

    public static void shutdown() {
        Connection rabbitConnection = connection;
        if (rabbitConnection != null) {
            try {
                rabbitConnection.close(1000);
            } catch (Exception ignored) {
                // Ignore shutdown failures.
            } finally {
                connection = null;
            }
        }
    }

    private static Connection getConnection(AppConfig config) throws Exception {
        Connection existing = connection;
        if (existing == null || !existing.isOpen()) {
            synchronized (MessagingService.class) {
                existing = connection;
                if (existing == null || !existing.isOpen()) {
                    ConnectionFactory factory = new ConnectionFactory();
                    factory.setHost(config.getRabbitmqHost());
                    factory.setPort(config.getRabbitmqPort());
                    factory.setUsername(config.getRabbitmqUsername());
                    factory.setPassword(config.getRabbitmqPassword());
                    factory.setVirtualHost(config.getRabbitmqVirtualHost());
                    factory.setConnectionTimeout(3000);
                    factory.setHandshakeTimeout(3000);
                    factory.setRequestedHeartbeat(20);
                    connection = factory.newConnection("devops-profile-war");
                    existing = connection;
                }
            }
        }
        return existing;
    }

    private static void shutdownBrokenConnection() {
        try {
            shutdown();
        } catch (Exception ignored) {
            // Ignore cleanup errors after a failed RabbitMQ check.
        }
    }

    private static String safeMessage(String message) {
        if (message == null || message.isBlank()) {
            return "No error message returned.";
        }
        return message
                .replaceAll("(?i)password=[^&\\s]+", "password=****")
                .replaceAll("(?i)amqp://[^@]+@", "amqp://****@")
                .replaceAll("(?i)Authentication failure.*", "Authentication failure. Check RabbitMQ username, password, and virtual host.");
    }
}
