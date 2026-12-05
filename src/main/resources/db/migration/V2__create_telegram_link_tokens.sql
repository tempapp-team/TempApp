
CREATE TABLE telegram_link_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL REFERENCES users(id)
        ON DELETE CASCADE,

    token_hash VARCHAR(64) NOT NULL UNIQUE,

    expires_at TIMESTAMPTZ NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_telegram_link_tokens_user
    ON telegram_link_tokens(user_id);

CREATE INDEX idx_telegram_link_tokens_expires
    ON telegram_link_tokens(expires_at);
