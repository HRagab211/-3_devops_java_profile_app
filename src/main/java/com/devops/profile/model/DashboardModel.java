package com.devops.profile.model;

import com.devops.profile.config.AppConfig;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

public final class DashboardModel {
    private final AppConfig config;
    private final DatabaseResult database;
    private final CacheResult cache;
    private final MessagingResult messaging;
    private final String serverInfo;
    private final String javaVersion;
    private final String renderedAt;

    public DashboardModel(AppConfig config, DatabaseResult database, CacheResult cache, MessagingResult messaging, String serverInfo) {
        this.config = config;
        this.database = database;
        this.cache = cache;
        this.messaging = messaging;
        this.serverInfo = serverInfo;
        this.javaVersion = System.getProperty("java.version", "unknown");
        this.renderedAt = OffsetDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
    }

    public String getAppName() {
        return config.getAppName();
    }

    public String getAppEnvironment() {
        return config.getAppEnvironment();
    }

    public String getDbEndpoint() {
        return config.getDbEndpoint();
    }

    public String getMemcachedEndpoint() {
        return config.getMemcachedEndpoint();
    }

    public String getRabbitmqEndpoint() {
        return config.getRabbitmqEndpoint();
    }

    public DatabaseResult getDatabase() {
        return database;
    }

    public CacheResult getCache() {
        return cache;
    }

    public MessagingResult getMessaging() {
        return messaging;
    }

    public Profile getProfile() {
        return database.getProfile();
    }

    public String getProfileFullName() {
        Profile profile = database.getProfile();
        return profile == null ? "Database profile unavailable" : profile.getFullName();
    }

    public String getProfileRoleTitle() {
        Profile profile = database.getProfile();
        return profile == null ? "Check MySQL connection" : profile.getRoleTitle();
    }

    public String getProfileStackSummary() {
        Profile profile = database.getProfile();
        return profile == null ? "The index page still renders while dependency status is shown on the right." : profile.getStackSummary();
    }

    public String getServerInfo() {
        return serverInfo;
    }

    public String getJavaVersion() {
        return javaVersion;
    }

    public String getRenderedAt() {
        return renderedAt;
    }
}
