package com.devops.profile.service;

import com.devops.profile.config.AppConfig;
import com.devops.profile.model.DatabaseResult;
import com.devops.profile.model.Profile;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public final class DatabaseService {
    private static volatile HikariDataSource dataSource;

    private DatabaseService() {
    }

    public static DatabaseResult loadProfile(AppConfig config) {
        try {
            HikariDataSource ds = getDataSource(config);
            try (Connection connection = ds.getConnection()) {
                prepareSchema(connection);
                Profile profile = findOrCreateProfile(connection);
                return DatabaseResult.up("Connected to MySQL and loaded profile row #" + profile.getId(), profile);
            }
        } catch (Exception exception) {
            return DatabaseResult.down(exception.getClass().getSimpleName() + ": " + safeMessage(exception.getMessage()));
        }
    }

    public static void shutdown() {
        HikariDataSource ds = dataSource;
        if (ds != null) {
            ds.close();
            dataSource = null;
        }
    }

    private static HikariDataSource getDataSource(AppConfig config) {
        HikariDataSource existing = dataSource;
        if (existing == null) {
            synchronized (DatabaseService.class) {
                existing = dataSource;
                if (existing == null) {
                    HikariConfig hikari = new HikariConfig();
                    hikari.setJdbcUrl(config.getDbUrl());
                    hikari.setUsername(config.getDbUser());
                    hikari.setPassword(config.getDbPassword());
                    hikari.setMaximumPoolSize(5);
                    hikari.setMinimumIdle(1);
                    hikari.setPoolName("devops-profile-hikari");
                    hikari.setConnectionTimeout(3000);
                    hikari.setValidationTimeout(2000);
                    hikari.setInitializationFailTimeout(-1);
                    dataSource = new HikariDataSource(hikari);
                    existing = dataSource;
                }
            }
        }
        return existing;
    }

    private static void prepareSchema(Connection connection) throws Exception {
        String sql = "CREATE TABLE IF NOT EXISTS devops_profiles ("
                + "id BIGINT PRIMARY KEY AUTO_INCREMENT,"
                + "full_name VARCHAR(120) NOT NULL,"
                + "role_title VARCHAR(120) NOT NULL,"
                + "stack_summary VARCHAR(255) NOT NULL,"
                + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4";

        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static Profile findOrCreateProfile(Connection connection) throws Exception {
        try (Statement statement = connection.createStatement();
             ResultSet count = statement.executeQuery("SELECT COUNT(*) FROM devops_profiles")) {
            if (count.next() && count.getLong(1) == 0) {
                insertDefaultProfile(connection);
            }
        }

        String sql = "SELECT id, full_name, role_title, stack_summary FROM devops_profiles ORDER BY id ASC LIMIT 1";
        try (Statement statement = connection.createStatement(); ResultSet resultSet = statement.executeQuery(sql)) {
            if (resultSet.next()) {
                return new Profile(
                        resultSet.getLong("id"),
                        resultSet.getString("full_name"),
                        resultSet.getString("role_title"),
                        resultSet.getString("stack_summary")
                );
            }
        }

        throw new IllegalStateException("Profile table is empty after initialization.");
    }

    private static void insertDefaultProfile(Connection connection) throws Exception {
        String sql = "INSERT INTO devops_profiles (full_name, role_title, stack_summary) VALUES (?, ?, ?)";
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, "DevOps Candidate");
            preparedStatement.setString(2, "Java / Tomcat / Maven Deployment Profile");
            preparedStatement.setString(3, "WAR deployment, MySQL persistence, Memcached cache, RabbitMQ messaging, Linux service ready.");
            preparedStatement.executeUpdate();
        }
    }

    private static String safeMessage(String message) {
        if (message == null || message.isBlank()) {
            return "No error message returned.";
        }
        return message.replaceAll("(?i)password=[^&\\s]+", "password=****");
    }
}
