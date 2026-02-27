-- ============================================================
-- Personalized News Aggregator - Database Schema
-- MySQL 8.0+
-- Instructions: Run this script ONCE to set up the database.
--   mysql -u root -p < schema.sql
-- ============================================================

-- Create and select the database
CREATE DATABASE IF NOT EXISTS news_aggregator
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE news_aggregator;

-- -------------------------------------------------------
-- Table: users
-- Stores registered application users.
-- password_hash holds a SHA-256 hex digest of the password.
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            INT          NOT NULL AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(64)  NOT NULL,          -- SHA-256 hex = 64 chars
    email         VARCHAR(120) NOT NULL UNIQUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    INDEX idx_username (username)
) ENGINE=InnoDB;

-- -------------------------------------------------------
-- Table: preferences
-- Stores the news categories a user is interested in.
-- One row per (user, category) combination.
-- Supported categories mirror the NewsAPI 'category' param.
-- -------------------------------------------------------
CREATE TABLE IF NOT EXISTS preferences (
    id         INT         NOT NULL AUTO_INCREMENT,
    user_id    INT         NOT NULL,
    category   ENUM(
                    'technology',
                    'sports',
                    'business',
                    'entertainment',
                    'health',
                    'science'
               ) NOT NULL,
    created_at TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (id),
    -- Each user can have a given category only once
    UNIQUE KEY uq_user_category (user_id, category),
    CONSTRAINT fk_preferences_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
) ENGINE=InnoDB;
