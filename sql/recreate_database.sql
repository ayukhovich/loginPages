-- Complete Database Setup Script
-- Run this script in MySQL Workbench, DBeaver or via command line

USE testLogin;

-- Drop existing tables (in correct order due to foreign keys)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS user_deactivations;
DROP TABLE IF EXISTS user_activity_logs;
DROP TABLE IF EXISTS api_keys;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS roles;
SET FOREIGN_KEY_CHECKS = 1;

-- Create roles table
CREATE TABLE roles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    default_role BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME
);

-- Create users table
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    username VARCHAR(100),
    email VARCHAR(255) NOT NULL UNIQUE,
    role_id BIGINT NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_token VARCHAR(255),
    token_expiry_date DATETIME,
    verification_email_sent_at DATETIME,
    verified_at DATETIME,
    manually_verified BOOLEAN NOT NULL DEFAULT FALSE,
    verified_by VARCHAR(50),
    created_at DATETIME,
    updated_at DATETIME,
    last_activity DATETIME,
    FOREIGN KEY (role_id) REFERENCES roles(id)
);

-- Create indexes for users
CREATE INDEX idx_users_user_id ON users(user_id);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_verification_token ON users(verification_token);

-- Create api_keys table
CREATE TABLE api_keys (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    api_key VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    expiry_date DATETIME NOT NULL,
    created_at DATETIME NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_api_keys_api_key ON api_keys(api_key);
CREATE INDEX idx_api_keys_user_id ON api_keys(user_id);

-- Create user_activity_logs table
CREATE TABLE user_activity_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    activity_type VARCHAR(50) NOT NULL,
    timestamp DATETIME NOT NULL,
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_activity_logs_user_id ON user_activity_logs(user_id);
CREATE INDEX idx_activity_logs_timestamp ON user_activity_logs(timestamp);

-- Create user_deactivations table
CREATE TABLE user_deactivations (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    deactivated_at DATETIME NOT NULL,
    reactivates_at DATETIME,
    reason VARCHAR(500),
    deactivated_by BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (deactivated_by) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX idx_deactivations_user_id ON user_deactivations(user_id);
CREATE INDEX idx_deactivations_deactivated_at ON user_deactivations(deactivated_at);

-- Insert default roles
INSERT INTO roles (name, description, default_role, created_at) VALUES 
    ('ADMIN', 'Administrator role with full access', FALSE, NOW()),
    ('USER', 'Default user role', TRUE, NOW());

-- Insert default admin user
-- Password: admin (BCrypt encoded)
INSERT INTO users (user_id, password, username, email, role_id, verified, created_at, updated_at)
SELECT 
    'admin',
    '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG',
    'Administrator',
    'admin@example.com',
    id,
    TRUE,
    NOW(),
    NOW()
FROM roles WHERE name = 'ADMIN';

-- Verify
SELECT 'Setup Complete!' as status;
SELECT * FROM roles;
SELECT id, user_id, username, verified FROM users;
