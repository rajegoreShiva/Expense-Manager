CREATE TABLE IF NOT EXISTS transactions (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    account_id UUID NOT NULL,
    destination_account_id UUID null,
    category_id UUID NULL,
    type VARCHAR(20) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    transaction_date DATE NOT NULL,
    description VARCHAR(255) NOT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_transactions_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES accounts (id),
    CONSTRAINT fk_transactions_destination_account FOREIGN KEY (destination_account_id) REFERENCES accounts (id),
    CONSTRAINT fk_transactions_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT chk_transactions_type CHECK (type IN ('INCOME', 'EXPENSE', 'TRANSFER')),
    CONSTRAINT chk_transactions_amount CHECK (amount > 0),
    CONSTRAINT chk_transactions_type_rules CHECK (
        (
            type = 'TRANSFER'
            AND destination_account_id IS NOT NULL
            AND destination_account_id <> account_id
            AND category_id IS NULL
        )
        OR (
            type IN ('INCOME', 'EXPENSE')
            AND destination_account_id IS NULL
            AND category_id IS NOT NULL
        )
    )
);
CREATE INDEX IF NOT EXISTS idx_transactions_user_date ON transactions (user_id, transaction_date DESC, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_transactions_user_account_date ON transactions (user_id, account_id, transaction_date DESC);
CREATE INDEX IF NOT EXISTS idx_transactions_user_category_date ON transactions (user_id, category_id, transaction_date DESC);
CREATE INDEX IF NOT EXISTS idx_transactions_dest_account ON transactions (destination_account_id)
WHERE destination_account_id IS NOT NULL;