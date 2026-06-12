package com.devops.profile.config;

import io.github.cdimascio.dotenv.Dotenv;

import java.util.Objects;

public final class AppConfig {
    private static final Dotenv DOTENV = loadDotenv();

    private final String appName;
    private final String appEnvironment;
    private final String dbHost;
    private final int dbPort;
    private final String dbName;
    private final String dbUser;
    private final String dbPassword;
    private final String dbUrl;
    private final String memcachedHost;
    private final int memcachedPort;
    private final String rabbitmqHost;
    private final int rabbitmqPort;
    private final String rabbitmqUsername;
    private final String rabbitmqPassword;
    private final String rabbitmqVirtualHost;
    private final String rabbitmqQueue;

    private AppConfig() {
        this.appName = get("APP_NAME", "DevOps Profile WAR");
        this.appEnvironment = get("APP_ENV", "local");
        this.dbHost = get("DB_HOST", "localhost");
        this.dbPort = getInt("DB_PORT", 3306);
        this.dbName = get("DB_NAME", "profile_app");
        this.dbUser = get("DB_USER", "profile_user");
        this.dbPassword = get("DB_PASSWORD", "profile_password");
        this.dbUrl = get("DB_URL", buildJdbcUrl(dbHost, dbPort, dbName));
        this.memcachedHost = get("MEMCACHED_HOST", "localhost");
        this.memcachedPort = getInt("MEMCACHED_PORT", 11211);
        this.rabbitmqHost = get("RABBITMQ_HOST", "localhost");
        this.rabbitmqPort = getInt("RABBITMQ_PORT", 5672);
        this.rabbitmqUsername = get("RABBITMQ_USERNAME", "guest");
        this.rabbitmqPassword = get("RABBITMQ_PASSWORD", "guest");
        this.rabbitmqVirtualHost = get("RABBITMQ_VHOST", "/");
        this.rabbitmqQueue = get("RABBITMQ_QUEUE", "devops.profile.health");
    }

    public static AppConfig load() {
        return new AppConfig();
    }

    private static Dotenv loadDotenv() {
        try {
            return Dotenv.configure()
                    .directory(resolveDotenvDirectory())
                    .filename(resolveDotenvFilename())
                    .ignoreIfMalformed()
                    .ignoreIfMissing()
                    .load();
        } catch (Exception exception) {
            return null;
        }
    }

    private static String resolveDotenvDirectory() {
        String fromEnvironment = System.getenv("APP_DOTENV_DIR");
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment.trim();
        }

        String fromSystemProperty = System.getProperty("APP_DOTENV_DIR");
        if (fromSystemProperty != null && !fromSystemProperty.isBlank()) {
            return fromSystemProperty.trim();
        }

        return ".";
    }

    private static String resolveDotenvFilename() {
        String fromEnvironment = System.getenv("APP_DOTENV_FILE");
        if (fromEnvironment != null && !fromEnvironment.isBlank()) {
            return fromEnvironment.trim();
        }

        String fromSystemProperty = System.getProperty("APP_DOTENV_FILE");
        if (fromSystemProperty != null && !fromSystemProperty.isBlank()) {
            return fromSystemProperty.trim();
        }

        return ".env";
    }

    private static String get(String key, String defaultValue) {
        String envValue = System.getenv(key);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }

        String propertyValue = System.getProperty(key);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue.trim();
        }

        if (DOTENV != null) {
            String dotenvValue = DOTENV.get(key);
            if (dotenvValue != null && !dotenvValue.isBlank()) {
                return dotenvValue.trim();
            }
        }

        return defaultValue;
    }

    private static int getInt(String key, int defaultValue) {
        String rawValue = get(key, Integer.toString(defaultValue));
        try {
            return Integer.parseInt(rawValue);
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private static String buildJdbcUrl(String host, int port, String database) {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=utf8";
    }

    public String getAppName() {
        return appName;
    }

    public String getAppEnvironment() {
        return appEnvironment;
    }

    public String getDbHost() {
        return dbHost;
    }

    public int getDbPort() {
        return dbPort;
    }

    public String getDbName() {
        return dbName;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbEndpoint() {
        return dbHost + ":" + dbPort + "/" + dbName;
    }

    public String getSafeDbUrl() {
        return Objects.requireNonNullElse(dbUrl, "").replaceAll("password=[^&]*", "password=****");
    }

    public String getMemcachedHost() {
        return memcachedHost;
    }

    public int getMemcachedPort() {
        return memcachedPort;
    }

    public String getMemcachedEndpoint() {
        return memcachedHost + ":" + memcachedPort;
    }

    public String getRabbitmqHost() {
        return rabbitmqHost;
    }

    public int getRabbitmqPort() {
        return rabbitmqPort;
    }

    public String getRabbitmqUsername() {
        return rabbitmqUsername;
    }

    public String getRabbitmqPassword() {
        return rabbitmqPassword;
    }

    public String getRabbitmqVirtualHost() {
        return rabbitmqVirtualHost;
    }

    public String getRabbitmqQueue() {
        return rabbitmqQueue;
    }

    public String getRabbitmqEndpoint() {
        return rabbitmqHost + ":" + rabbitmqPort + rabbitmqVirtualHost;
    }
}
