CREATE TABLE search_history (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT REFERENCES users(id) ON DELETE SET NULL,
    search_type VARCHAR(20) NOT NULL, -- IMAGE, TEXT
    query_text TEXT,
    filters_json JSONB DEFAULT '{}'::jsonb,
    results_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_search_history_user ON search_history(user_id, created_at DESC);