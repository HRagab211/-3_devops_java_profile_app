package com.devops.profile.model;

public final class CacheResult {
    private final boolean up;
    private final String message;
    private final String event;
    private final long indexHits;

    private CacheResult(boolean up, String message, String event, long indexHits) {
        this.up = up;
        this.message = message;
        this.event = event;
        this.indexHits = indexHits;
    }

    public static CacheResult up(String message, String event, long indexHits) {
        return new CacheResult(true, message, event, indexHits);
    }

    public static CacheResult down(String message) {
        return new CacheResult(false, message, "UNAVAILABLE", 0);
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

    public long getIndexHits() {
        return indexHits;
    }
}
