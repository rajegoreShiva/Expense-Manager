ALTER TABLE users
    ADD CONSTRAINT chk_users_role CHECK (role IN ('USER', 'ADMIN'));

ALTER TABLE accounts
    ADD COLUMN IF NOT EXISTS version BIGINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT chk_accounts_type CHECK (type IN ('CASH', 'BANK', 'SAVINGS', 'CREDIT_CARD', 'WALLET'));

CREATE TABLE IF NOT EXISTS categories (
    id UUID PRIMARY KEY,
    user_id UUID NULL,
    name VARCHAR(100) NOT NULL, 
    type VARCHAR(20) NOT NULL,
    icon VARCHAR(50) NULL,
    color VARCHAR(20) NULL,
    is_system BOOLEAN NOT NULL DEFAULT FALSE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_categories_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_categories_type CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_categories_system_user CHECK (
        (is_system = TRUE AND user_id IS NULL)
        OR (is_system = FALSE AND user_id IS NOT NULL)
    )
);

CREATE UNIQUE INDEX IF NOT EXISTS uq_categories_system_name_type
    ON categories (LOWER(name), type)
    WHERE user_id IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS uq_categories_user_name_type
    ON categories (user_id, LOWER(name), type)
    WHERE user_id IS NOT NULL;

CREATE INDEX IF NOT EXISTS idx_categories_user_active_type
    ON categories (user_id, active, type);
