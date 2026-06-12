package com.devops.profile.model;

public final class MessagingResult {
    private final boolean up;
    private final String message;
    private final String event;
    private final String queueName;
    private final long queueMessageCount;

    private MessagingResult(boolean up, String message, String event, String queueName, long queueMessageCount) {
        this.up = up;
        this.message = message;
        this.event = event;
        this.queueName = queueName;
        this.queueMessageCount = queueMessageCount;
    }

    public static MessagingResult up(String message, String event, String queueName, long queueMessageCount) {
        return new MessagingResult(true, message, event, queueName, queueMessageCount);
    }

    public static MessagingResult down(String message, String queueName) {
        return new MessagingResult(false, message, "UNAVAILABLE", queueName, 0);
    }

    public boolean isUp() {
        return up;
    }

    public String getMessage() {
        return message;
    }

    public String getEvent() {
        return event;
    }

    public String getQueueName() {
        return queueName;
    }

    public long getQueueMessageCount() {
        return queueMessageCount;
    }
}
