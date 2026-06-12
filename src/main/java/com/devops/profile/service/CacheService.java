package com.devops.profile.service;

import com.devops.profile.config.AppConfig;
import com.devops.profile.model.CacheResult;
import net.spy.memcached.MemcachedClient;

import java.net.InetSocketAddress;
import java.util.concurrent.TimeUnit;

public final class CacheService {
    private static final String HITS_KEY = "devops-profile:index:hits";
    private static volatile MemcachedClient client;

    private CacheService() {
    }

    public static CacheResult check(AppConfig config) {
        try {
            MemcachedClient memcached = getClient(config);
            Object currentValue = memcached.get(HITS_KEY);
            String event = currentValue == null ? "MISS" : "HIT";
            long nextHits = parseLong(currentValue) + 1;
            memcached.set(HITS_KEY, 3600, Long.toString(nextHits)).get(2, TimeUnit.SECONDS);
            return CacheResult.up("Memcached read/write succeeded.", event, nextHits);
        } catch (Exception exception) {
            return CacheResult.down(exception.getClass().getSimpleName() + ": " + safeMessage(exception.getMessage()));
        }
    }

    public static void shutdown() {
        MemcachedClient memcached = client;
        if (memcached != null) {
            memcached.shutdown(1, TimeUnit.SECONDS);
            client = null;
        }
    }

    private static MemcachedClient getClient(AppConfig config) throws Exception {
        MemcachedClient existing = client;
        if (existing == null) {
            synchronized (CacheService.class) {
                existing = client;
                if (existing == null) {
                    client = new MemcachedClient(new InetSocketAddress(config.getMemcachedHost(), config.getMemcachedPort()));
                    existing = client;
                }
            }
        }
        return existing;
    }

    private static long parseLong(Object value) {
        if (value == null) {
            return 0;
        }
        try {
            return Long.parseLong(value.toString());
        } catch (NumberFormatException exception) {
            return 0;
        }
    }

    private static String safeMessage(String message) {
        if (message == null || message.isBlank()) {
            return "No error message returned.";
        }
        return message;
    }
}
