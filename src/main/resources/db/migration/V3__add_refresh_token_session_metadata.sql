ALTER TABLE refresh_token
    ADD COLUMN IF NOT EXISTS last_used_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ADD COLUMN IF NOT EXISTS ip_address VARCHAR(64),
    ADD COLUMN IF NOT EXISTS user_agent VARCHAR(512);

UPDATE refresh_token
SET last_used_at = created_at
WHERE last_used_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_refresh_token_username_created_at
    ON refresh_token (username, created_at DESC);
