-- 1. Enable pgvector extension
CREATE EXTENSION IF NOT EXISTS vector;

-- 2. Products table (100% aligned with Scraper JSON + AI pgvector)
CREATE TABLE products (
    id BIGSERIAL PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    name VARCHAR(255) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'EGP',
    product_url TEXT NOT NULL UNIQUE,
    image_url TEXT NOT NULL,
    description TEXT,
    category VARCHAR(100),
    slot VARCHAR(30),       -- TOP, BOTTOM, FOOTWEAR, ACCESSORY, OUTERWEAR (Auto-detected or provided)
    gender VARCHAR(30),     -- MEN, WOMEN, UNISEX
    in_stock BOOLEAN NOT NULL DEFAULT TRUE,
    attributes JSONB DEFAULT '{}'::jsonb,
    image_embedding vector(512), -- Nullable until AI service embeds it
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 3. Indexes for fast filtering & pgvector cosine similarity search
CREATE INDEX idx_products_brand ON products(brand);
CREATE INDEX idx_products_slot_stock ON products(slot, in_stock);
CREATE INDEX idx_products_gender ON products(gender);
CREATE INDEX idx_products_price ON products(price);
CREATE INDEX idx_products_attributes_gin ON products USING GIN (attributes);

-- HNSW Index for Cosine Similarity (<=>) on 512-dim OpenCLIP vectors
CREATE INDEX idx_products_embedding_hnsw
    ON products USING hnsw (image_embedding vector_cosine_ops);

-- 4. Scraper run logs table
CREATE TABLE scraper_runs (
    id BIGSERIAL PRIMARY KEY,
    brand VARCHAR(100) NOT NULL,
    status VARCHAR(30) NOT NULL, -- RUNNING, SUCCESS, FAILED
    items_scraped INT DEFAULT 0,
    items_created INT DEFAULT 0,
    items_updated INT DEFAULT 0,
    error_message TEXT,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    finished_at TIMESTAMP
);