# DB_SCHEMA.md — Database Schema Definition

PostgreSQL database design for **Expense & Budget Manager**, covering existing tables (`V1`) and all remaining MVP (and Phase-2) entities.
- Architectural rules & concurrency patterns: [ARCHITECTURE.md](./ARCHITECTURE.md)
- Product scope & MVP build order: [01-expense-budget-manager.md](./01-expense-budget-manager.md)

---

## 1. Entity-Relationship Overview

```text
users (1) ────────< (N) refresh_tokens
  │
  ├───────< (N) accounts
  │               │
  │               ├────< (N) transactions [account_id]
  │               └────< (N) transactions [destination_account_id, TRANSFER only]
  │
  ├───────< (N) categories (nullable user_id if system defaults are shared)
  │               │
  │               ├────< (N) transactions [category_id, INCOME/EXPENSE only]
  │               └────< (N) budgets [category_id, NULL = overall monthly budget]
  │
  └───────< (N) budgets
```

---

## 2. Existing Tables (`V1__init_auth_and_accounts.sql`)

| Table | Purpose | Key Columns & Constraints |
| :--- | :--- | :--- |
| **`users`** | Application users (`USER`, `ADMIN`) | `id` (`UUID` PK), `email` (`VARCHAR(255)` UNIQUE NOT NULL), `password`, `first_name`, `last_name`, `active`, `role`, `created_at`, `updated_at` |
| **`refresh_tokens`** | Revocable session refresh tokens | `id` (`UUID` PK), `token` (`VARCHAR(255)` UNIQUE NOT NULL), `user_id` (FK → `users.id` ON DELETE CASCADE), `expires_at`, `revoked`; Index `(user_id)` |
| **`accounts`** | User financial accounts (`CASH`, `BANK`, `SAVINGS`, `CREDIT_CARD`, `WALLET`) | `id` (`UUID` PK), `user_id` (FK → `users.id`), `name`, `type`, `currency` (`CHAR/VARCHAR(3)`), `balance` (`NUMERIC(19,2)`), `active`, `created_at`, `updated_at`; Index `(user_id, active)` |

> **Planned Migration Addition to `accounts` (before Transaction module)**:
> Add `version BIGINT NOT NULL DEFAULT 0` to `accounts` for JPA `@Version` optimistic locking when concurrent transactions/transfers update balances.

---

## 3. Remaining MVP Entities (To Be Built via Flyway Migrations)

### 3.1 `categories` (MVP 4.3 — Build Next)

Uses **Shared System Rows** (`user_id IS NULL` + `is_system = TRUE` for global starter defaults, combined with user-defined categories where `user_id` is set and `is_system = FALSE`) for `INCOME` and `EXPENSE`.

| Column | PostgreSQL Type | Nullable | Constraints / Notes |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | NO | Primary key |
| `user_id` | `UUID` | YES | FK → `users(id)` ON DELETE CASCADE. `NULL` = global system default category; non-null = user-created category |
| `name` | `VARCHAR(100)` | NO | Trimmed display name (e.g., `Groceries`, `Salary`) |
| `type` | `VARCHAR(20)` | NO | `CHECK (type IN ('INCOME', 'EXPENSE'))` |
| `icon` | `VARCHAR(50)` | YES | Optional UI icon identifier (e.g., `utensils`, `briefcase`) |
| `color` | `VARCHAR(20)` | YES | Optional hex/token color (e.g., `#10B981`) |
| `is_system` | `BOOLEAN` | NO | Default `FALSE`; prevents users from editing/deleting system categories |
| `active` | `BOOLEAN` | NO | Default `TRUE` (soft delete so historical transactions remain intact) |
| `created_at` | `TIMESTAMP` | NO | Audit timestamp |
| `updated_at` | `TIMESTAMP` | NO | Audit timestamp |

**Constraints & Indexes**:
- **Partial Unique Index (System)**: `(LOWER(name), type) WHERE user_id IS NULL`
- **Partial Unique Index (User)**: `(user_id, LOWER(name), type) WHERE user_id IS NOT NULL`
- **Lookup Index**: `(user_id, active, type)`
- **Integrity Check**: `CHECK ((is_system = TRUE AND user_id IS NULL) OR (is_system = FALSE AND user_id IS NOT NULL))`

> **Finalized Design Rules (`CategoryService`)**:
> - Read queries return both active user categories and active system defaults (`(user_id = :userId OR user_id IS NULL) AND active = TRUE`).
> - Block users from updating or deactivating/deleting rows where `is_system = TRUE` (return `403 Forbidden` or `400 Bad Request` cleanly via `GlobalExceptionHandler`).
> - On create/rename, check uniqueness against **both** the user's categories and system categories of the same `type` so a user cannot create a confusing duplicate of a built-in category.

---

### 3.2 `transactions` (MVP 4.4 — Core Ledger)

Records `INCOME`, `EXPENSE`, and `TRANSFER` movements. Every change must atomically update related account balance(s) within one `@Transactional` boundary.

| Column | PostgreSQL Type | Nullable | Constraints / Notes |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | NO | Primary key |
| `user_id` | `UUID` | NO | FK → `users(id)` |
| `account_id` | `UUID` | NO | FK → `accounts(id)` (source account for `EXPENSE`/`TRANSFER`; target account for `INCOME`) |
| `destination_account_id` | `UUID` | YES | FK → `accounts(id)` (`TRANSFER` only; `NULL` for `INCOME`/`EXPENSE`) |
| `category_id` | `UUID` | YES | FK → `categories(id)` (required for `INCOME`/`EXPENSE`; `NULL` for `TRANSFER`) |
| `type` | `VARCHAR(20)` | NO | `CHECK (type IN ('INCOME', 'EXPENSE', 'TRANSFER'))` |
| `amount` | `NUMERIC(19, 2)` | NO | Always positive; `CHECK (amount > 0)` |
| `transaction_date` | `DATE` | NO | Business date of transaction (maps to Java `LocalDate`) |
| `description` | `VARCHAR(255)` | NO | Short summary (e.g., `"Trader Joe's"`, `"Monthly Rent"`) |
| `notes` | `TEXT` | YES | Optional detailed memo |
| `created_at` | `TIMESTAMP` | NO | Audit timestamp |
| `updated_at` | `TIMESTAMP` | NO | Audit timestamp |

**Constraints & Indexes**:
- **Transfer vs Income/Expense Integrity Check**:
  - When `type = 'TRANSFER'`: `destination_account_id IS NOT NULL`, `destination_account_id <> account_id`, and `category_id IS NULL`.
  - When `type IN ('INCOME', 'EXPENSE')`: `destination_account_id IS NULL` and `category_id IS NOT NULL`.
- **Composite Indexes (Critical for Pagination, Filtering & Reports)**:
  - `idx_transactions_user_date`: `(user_id, transaction_date DESC, created_at DESC)`
  - `idx_transactions_user_account_date`: `(user_id, account_id, transaction_date DESC)`
  - `idx_transactions_user_category_date`: `(user_id, category_id, transaction_date DESC)`
  - `idx_transactions_dest_account`: `(destination_account_id) WHERE destination_account_id IS NOT NULL`

---

### 3.3 `budgets` (MVP 4.5)

Supports both an **overall monthly budget** (`category_id IS NULL`) and **per-category monthly budgets** (`category_id IS NOT NULL`).

| Column | PostgreSQL Type | Nullable | Constraints / Notes |
| :--- | :--- | :--- | :--- |
| `id` | `UUID` | NO | Primary key |
| `user_id` | `UUID` | NO | FK → `users(id)` ON DELETE CASCADE |
| `category_id` | `UUID` | YES | FK → `categories(id)`. `NULL` = overall monthly budget across all expenses |
| `budget_year` | `INTEGER` | NO | `CHECK (budget_year BETWEEN 2000 AND 2100)` |
| `budget_month` | `SMALLINT` | NO | `CHECK (budget_month BETWEEN 1 AND 12)` |
| `limit_amount` | `NUMERIC(19, 2)` | NO | `CHECK (limit_amount > 0)` |
| `created_at` | `TIMESTAMP` | NO | Audit timestamp |
| `updated_at` | `TIMESTAMP` | NO | Audit timestamp |

**Constraints & Indexes**:
- **Partial Unique Index (Overall Monthly Budget)**: `(user_id, budget_year, budget_month) WHERE category_id IS NULL`
- **Partial Unique Index (Category Budget)**: `(user_id, category_id, budget_year, budget_month) WHERE category_id IS NOT NULL`
- **Query Index**: `(user_id, budget_year, budget_month)`

> **Important Architectural Rule**: Do **not** store `spent_amount` or `remaining_amount` as columns on `budgets`. Computing them via SQL `SUM(amount)` over `transactions` (filtering `type = 'EXPENSE'` in that month/year) prevents stale/corrupted budget numbers when transactions are backdated, edited, or deleted.

---

## 4. Dashboard & Reports (Read Models — No New Tables Needed)

`Dashboard` (MVP 4.6) and `Reports` (MVP 4.7) should query `accounts`, `transactions`, and `budgets` directly using **aggregated PostgreSQL queries** and **DTO projections**:
- **Dashboard**: Current total balance across active accounts (`accounts`), current month income/expense/net savings (`transactions`), budget usage (`budgets` + `transactions`), and top N recent transactions.
- **Reports**: Monthly income vs. expense (`DATE_TRUNC('month', transaction_date)`), category breakdown (`GROUP BY category_id`), spending trend, and account balance snapshot.

---

## 5. Post-MVP / Phase 2 Entity (Product Vision — Section 2)

Do **not** implement until MVP (Auth → CSV) is complete and tested:

### `recurring_transactions` (Future)
- Columns: `id` (`UUID` PK), `user_id` (FK), `account_id` (FK), `destination_account_id` (FK NULL), `category_id` (FK NULL), `type`, `amount` (`NUMERIC(19,2)`), `description`, `frequency` (`DAILY | WEEKLY | MONTHLY | YEARLY`), `interval_count` (`INTEGER`), `start_date` (`DATE`), `end_date` (`DATE` NULL), `next_run_date` (`DATE`), `active` (`BOOLEAN`), `created_at`, `updated_at`.
- Future link: add nullable `recurring_transaction_id` FK on `transactions`.

---

## 6. Recommended Flyway Migration Sequence

1. `V1__init_auth_and_accounts.sql` *(Done)* — `users`, `refresh_tokens`, `accounts`
2. `V2__add_account_version_and_categories.sql` — add `version` to `accounts` + create `categories` (and optional system default seed rows)
3. `V3__create_transactions.sql` — create `transactions` with check constraints & composite indexes
4. `V4__create_budgets.sql` — create `budgets` with partial unique indexes & check constraints
