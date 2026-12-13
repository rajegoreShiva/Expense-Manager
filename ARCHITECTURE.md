# ARCHITECTURE.md — Engineering & Architecture Guide

Persistent architectural reference for the **Expense & Budget Manager** portfolio project.
- Product specification & MVP scope: [01-expense-budget-manager.md](./01-expense-budget-manager.md)
- AI coding agent context & live work status: [AGENTS.md](./AGENTS.md)

---

## 1. Folder Structure Standards

### Backend (`backend/src/main/java/com/expensemanager/`)
Modular monolith organized by business domain. Keep controllers thin, keep business rules and ownership checks in services, and avoid direct cross-module repository coupling when a service boundary makes sense.

```text
com/expensemanager/
├── auth/             # Login, refresh, logout, JWT, CustomUserDetailsService
├── user/             # User entity, registration, profile (/me), admin user management
├── account/          # Accounts CRUD, soft-deactivation, balance updates with locking
├── category/         # Income & expense categories (system defaults + user-defined)
├── transaction/      # Income, expense, transfer, filtering/pagination, CSV import/export
├── budget/           # Monthly/category budgets & spent/remaining calculations
├── report/           # Dashboard summary + monthly/category/trend aggregations
├── common/
│   ├── audit/        # BaseAuditableEntity (@MappedSuperclass)
│   ├── dto/          # Shared PagedResponse<T> and cross-module DTOs
│   ├── exception/    # Base domain exceptions & GlobalExceptionHandler (@RestControllerAdvice)
│   ├── security/     # CurrentUserProvider / authenticated user lookup
│   └── utils/        # Input normalization & shared helpers
└── config/
    ├── security/     # SecurityConfig (CORS, stateless JWT filter), method security
    └── openapi/      # OpenAPI / Swagger configuration & Bearer auth scheme
```

Inside each domain module:
`controller/` → `service/` → `repository/` → `dto/` → `entity/` → `mapper/` → `exception/`

### Frontend (`frontend/src/`)
Feature-first architecture so each domain scales cleanly without bloating `components/` or `services/`.

```text
src/
├── app/                  # Router configuration, QueryClientProvider, AuthProvider, App shell
├── components/
│   ├── ui/               # Design-system primitives (Button, Input, Modal, Table, Badge)
│   └── shared/           # Domain-agnostic widgets (ConfirmDialog, EmptyState, Pagination, ErrorBanner)
├── layouts/              # AuthLayout (public), AppLayout (sidebar/topbar + protected outlet)
├── pages/                # Thin route-level pages composing feature components
├── features/
│   ├── auth/             # api/, components/, hooks/, schemas/, types/
│   ├── accounts/
│   ├── categories/
│   ├── transactions/
│   ├── budgets/
│   ├── dashboard/
│   ├── reports/
│   └── users/            # Profile & Admin Users
├── lib/                  # HTTP client (single-flight token refresh), queryClient, formatters
├── hooks/                # Reusable generic hooks (useDebounce, usePaginationParams)
└── types/                # Truly global types only (ApiError / ProblemDetail, PagedResponse<T>)
```

---

## 2. API Design Best Practices

- **API Versioning**: All REST endpoints live under `/api/v1/...`.
- **Standard Error Contract (RFC 9457 `ProblemDetail`)**:
  - Handled centrally in `GlobalExceptionHandler` (`@RestControllerAdvice`).
  - Include `status`, `title`, `detail`, `instance`, `timestamp`, and `fieldErrors` (for `@Valid` request validation failures).
  - Never leak stack traces or internal database details in production responses.
- **HTTP Status Semantics**:
  - `200 OK`: Successful reads/updates.
  - `201 Created`: Resource creation (`POST /register`, `POST /accounts`, etc., with `Location` header where appropriate).
  - `204 No Content`: `DELETE` / `/logout`.
  - `400 Bad Request`: Validation errors, malformed JSON, invalid parameters.
  - `401 Unauthorized`: Missing/invalid/expired credentials or tokens.
  - `403 Forbidden`: Authenticated user lacking required role (`ROLE_ADMIN`).
  - `404 Not Found`: Missing resource **or** resource owned by another user (prevents resource ID enumeration).
  - `409 Conflict`: Duplicate unique values (email, category name) or optimistic locking conflict.
- **Pagination & Filtering Contract**:
  - Wrap Spring `Page<T>` in a stable `PagedResponse<T>` (`items`, `page`, `size`, `totalItems`, `totalPages`, `hasNext`).
  - Cap maximum `size` (e.g., `100`) and whitelist sortable fields on `/api/v1/transactions`.
- **API Documentation**:
  - Use `springdoc-openapi-starter-webmvc-ui` for live OpenAPI 3 JSON (`/v3/api-docs`) and Swagger UI (`/swagger-ui/index.html`) with Bearer JWT security scheme.

---

## 3. Database Management (PostgreSQL + Flyway + JPA)

- **Schema Migrations**:
  - Use **Flyway** (`src/main/resources/db/migration/V{n}__{description}.sql`) as the single source of truth for schema changes.
  - Set `spring.jpa.hibernate.ddl-auto=validate` (with `update` disabled in runtime/prod) so Hibernate verifies entity mappings against Flyway migrations on startup.
- **Monetary Precision & Integrity**:
  - Always use `NUMERIC(19, 2)` (`BigDecimal`) for currency/amounts — never `float` or `double`.
  - Add DB `CHECK` constraints (`amount > 0` for transactions, `limit_amount > 0` for budgets).
- **Concurrency & Transfers**:
  - Account transfers must debit source and credit destination atomically inside one `@Transactional` boundary.
  - Use `@Version` (**optimistic locking**) on `Account` to prevent lost balance updates under concurrent requests; map `OptimisticLockingFailureException` to `409 Conflict`.
  - Enforce `sourceAccount != destinationAccount`, active account status, and matching currency rules in the service layer.
- **Indexing & Uniqueness**:
  - `users`: unique constraint/index on email (`LOWER(email)` / normalized lowercase).
  - `accounts`: composite index on `(user_id, active)`.
  - `categories`: **Shared System Rows** model (`user_id IS NULL` + `is_system = TRUE` for global defaults; `user_id` set + `is_system = FALSE` for custom user categories) with partial unique indexes on `(LOWER(name), type) WHERE user_id IS NULL` and `(user_id, LOWER(name), type) WHERE user_id IS NOT NULL`.
  - `transactions`: composite indexes on `(user_id, transaction_date DESC)`, `(user_id, account_id, transaction_date DESC)`, `(user_id, category_id, transaction_date DESC)`.
  - `budgets`: partial unique indexes on `(user_id, budget_year, budget_month) WHERE category_id IS NULL` and `(user_id, category_id, budget_year, budget_month) WHERE category_id IS NOT NULL`.
- **Soft Delete vs Hard Delete**:
  - **Accounts & Categories**: Soft delete (`active = false`) to preserve historical transaction integrity.
  - **Transactions**: Reverse account balance impact atomically inside `@Transactional` on deletion/edit.

---

## 4. React + TypeScript Best Practices

- **State Separation**:
  - **Server state** → `@tanstack/react-query` (caching, background refetch, targeted invalidation on mutations).
  - **URL state** → `react-router` `useSearchParams` for pagination, sorting, and filters so views remain shareable/refresh-safe.
  - **Client/Auth state** → Lightweight React Context (access token in memory + user profile bootstrap) or minimal Zustand only if complex UI state arises. Never put API data in a monolithic global store.
- **Single-Flight Auth Refresh**:
  - Centralize HTTP calls in `lib/apiClient` with an interceptor that catches `401`, shares **one** in-flight `/api/v1/auth/refresh` request across concurrent failed calls, retries them, and redirects to `/login` on refresh failure.
- **TypeScript Rules** (`tsconfig.app.json`):
  - Keep `erasableSyntaxOnly` and `verbatimModuleSyntax` clean: use `as const` objects + union types instead of TS `enum`, and `import type` for type-only imports.
  - Validate forms with **Zod** + **React Hook Form** and infer form types via `z.infer<typeof schema>`.
- **UX Standards**:
  - Every page implements loading skeletons, empty states with clear CTAs, inline validation errors, retryable error states, and confirmation dialogs for destructive actions.

---

## 5. Performance Optimization

- **Backend / Database**:
  - Keep `spring.jpa.open-in-view=false`; fetch all required fields inside `@Transactional`.
  - Prevent N+1 queries on transaction lists via `@EntityGraph` (for `@ManyToOne` associations) or JPQL DTO constructor projections (`SELECT new ...`).
  - Perform dashboard, budget spent, and report aggregations in **PostgreSQL SQL** (`SUM`, `CASE WHEN`, `GROUP BY`, `DATE_TRUNC`) — never fetch all transactions into Java memory to aggregate.
  - Stream CSV exports directly to the response writer and batch CSV imports (`hibernate.jdbc.batch_size`).
- **Frontend**:
  - Lazy-load heavy routes (`Reports`, `Dashboard`, `AdminUsers`) with `React.lazy` + `Suspense`.
  - Rely on `babel-plugin-react-compiler` (already enabled in Vite) instead of scattering manual `useMemo`/`useCallback`.
  - Use hierarchical TanStack Query keys, `placeholderData: keepPreviousData` on paginated tables, and 300ms debouncing on search inputs.

---

## 6. Free & Open-Source Technology Stack

| Layer | Purpose | Library / Tool |
| :--- | :--- | :--- |
| **Backend API Docs** | OpenAPI 3 + Swagger UI | `springdoc-openapi-starter-webmvc-ui` |
| **DB Migrations** | Versioned PostgreSQL migrations | `spring-boot-starter-flyway` + `flyway-database-postgresql` |
| **CSV** | Import / Export | `Apache Commons CSV` or `OpenCSV` |
| **Backend Testing** | Unit, API, Real Postgres | JUnit 5, Mockito, MockMvc, Testcontainers (`postgresql`) |
| **Frontend Routing** | Routes & URL search state | `react-router` |
| **Server State** | Caching & mutations | `@tanstack/react-query` |
| **Tables** | Sortable/filterable tables | `@tanstack/react-table` |
| **UI & Icons** | Accessible SaaS UI | `tailwindcss` + `shadcn/ui` (Radix) + `lucide-react` |
| **Forms & Validation** | Forms & schema validation | `react-hook-form` + `zod` + `@hookform/resolvers` |
| **Charts** | Dashboard & report charts | `recharts` |
| **Toasts** | Notifications | `sonner` |
| **Frontend Testing** | Component & flow tests | `vitest` + `@testing-library/react` + `msw` |

---

## 7. Delivery Milestones

1. **Foundation Hardening**: GlobalExceptionHandler (`ProblemDetail`), Flyway (`V1` schema + `ddl-auto=validate`), Swagger UI (`springdoc-openapi`), CORS, Testcontainers + MockMvc + unit tests.
2. **Core Domain Modules**: `Category` → `Transaction` (CRUD + transfer + `@Version` + filtering/pagination) → `Budget` → `Dashboard` & `Reports` → `CSV`.
3. **Frontend App**: Core dependencies + `apiClient` + Auth flow + Layout + Domain pages in MVP order.
4. **Ops & Portfolio Polish**: Multi-stage Dockerfiles + `docker-compose.yml`, GitHub Actions CI, root `README.md` with architecture/ER diagrams, screenshots, and engineering trade-offs.
