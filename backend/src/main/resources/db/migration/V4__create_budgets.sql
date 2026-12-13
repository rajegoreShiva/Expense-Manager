CREATE TABLE IF NOT EXISTS budgets (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    category_id UUID NULL,
    budget_year INTEGER NOT NULL,
    budget_month SMALLINT NOT NULL,
    limit_amount NUMERIC(19, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_budgets_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_budgets_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT chk_budgets_year CHECK (
        budget_year BETWEEN 2000 AND 2100
    ),
    CONSTRAINT chk_budgets_month CHECK (
        budget_month BETWEEN 1 AND 12
    ),
    CONSTRAINT chk_budgets_limit_amount CHECK (limit_amount > 0)
);
CREATE UNIQUE INDEX IF NOT EXISTS idx_budgets_user_year_month_no_category ON budgets (user_id, budget_year, budget_month)
WHERE category_id IS NULL;
CREATE UNIQUE INDEX IF NOT EXISTS idx_budgets_user_category_year_month ON budgets (user_id, category_id, budget_year, budget_month)
WHERE category_id IS NOT NULL;
CREATE INDEX IF NOT EXISTS idx_budgets_user_year_month ON budgets (user_id, budget_year, budget_month);