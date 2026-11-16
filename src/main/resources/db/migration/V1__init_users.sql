CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE users (
                       id BIGSERIAL PRIMARY KEY,
                       full_name VARCHAR(150) NOT NULL,
                       email VARCHAR(255) UNIQUE NOT NULL,
                       password_hash VARCHAR(255),
                       role VARCHAR(20) NOT NULL DEFAULT 'USER',
                       provider VARCHAR(20) NOT NULL DEFAULT 'LOCAL',
                       has_completed_onboarding BOOLEAN NOT NULL DEFAULT FALSE,
                       created_at TIMESTAMP DEFAULT now()
);