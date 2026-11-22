CREATE TABLE user_preferences (
                                  id BIGSERIAL PRIMARY KEY,
                                  user_id BIGINT NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
                                  gender VARCHAR(30),
                                  size_system VARCHAR(10) DEFAULT 'EU',
                                  top_size VARCHAR(20),
                                  bottom_size VARCHAR(20),
                                  shoe_size VARCHAR(20),
                                  preferred_styles TEXT[],
                                  favorite_colors TEXT[],
                                  price_tier VARCHAR(30),
                                  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);