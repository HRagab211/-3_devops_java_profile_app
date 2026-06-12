CREATE DATABASE IF NOT EXISTS profile_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'profile_user'@'%' IDENTIFIED BY 'profile_password';
GRANT ALL PRIVILEGES ON profile_app.* TO 'profile_user'@'%';
FLUSH PRIVILEGES;

USE profile_app;

CREATE TABLE IF NOT EXISTS devops_profiles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(120) NOT NULL,
    role_title VARCHAR(120) NOT NULL,
    stack_summary VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
