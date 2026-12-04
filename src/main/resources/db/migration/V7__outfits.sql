CREATE TABLE outfits (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    name VARCHAR(150) NOT NULL,
    occasion VARCHAR(80),
    style VARCHAR(80),
    total_price NUMERIC(10, 2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(10) NOT NULL DEFAULT 'EGP',
    share_token VARCHAR(64) UNIQUE,
    is_public BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE outfit_items (
    id BIGSERIAL PRIMARY KEY,
    outfit_id BIGINT NOT NULL REFERENCES outfits(id) ON DELETE CASCADE,
    product_id BIGINT NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    slot VARCHAR(30),
    position INT NOT NULL DEFAULT 0,
    added_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_outfit_product UNIQUE (outfit_id, product_id)
);

CREATE INDEX idx_outfits_user_created ON outfits(user_id, created_at DESC);
CREATE INDEX idx_outfit_items_outfit ON outfit_items(outfit_id, position ASC);