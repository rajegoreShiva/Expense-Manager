# Expense & Budget Manager

A full-stack personal finance SaaS application engineered as a **Spring Boot modular monolith** with **PostgreSQL**, **Flyway**, **JWT + revocable refresh-token authentication**, and a **React + TypeScript** frontend.

---

## 1. Problem Statement

Personal finance tools frequently suffer from two structural flaws:
1. **Data integrity bugs**: Concurrent transactions or double-submitted forms corrupt account balances, and stored "spent/remaining" columns drift out of sync whenever transactions are backdated, edited, or deleted.
2. **Toy-app architecture**: Tutorial CRUD apps couple controllers directly to JPA entities, rely on `ddl-auto=update`, skip ownership enforcement, and lack automated integration tests against a real database.

This project addresses those problems with production-oriented engineering patterns: versioned Flyway migrations (`ddl-auto=validate`), `@Version` optimistic locking on accounts, SQL-derived budget & report aggregations, strict user-ownership isolation, RFC 9457 `ProblemDetail` error contracts, and Testcontainers PostgreSQL testing.

---

## 2. Features

- **Authentication & Role-Based Access**: User registration, BCrypt password hashing, stateless JWT access tokens, DB-backed revocable refresh tokens, logout revocation, and `USER` / `ADMIN` authorization.
- **Accounts**: Manage financial accounts (`CASH`, `BANK`, `SAVINGS`, `CREDIT_CARD`, `WALLET`) with `NUMERIC(19, 2)` monetary precision, ISO 3-letter currency codes, `@Version` optimistic locking, soft deactivation, and per-user ownership isolation.
- **Categories**: Shared system starter categories (`INCOME` and `EXPENSE`) paired with user-defined categories and soft deletion.
- **Transactions**: Income, expense, and atomic inter-account transfers (`@Transactional`) with pagination, sorting, multi-criteria filtering, and date-range queries.
- **Budgets**: Monthly overall and per-category budgets with real-time SQL-aggregated spent, remaining, and exceeded indicators.
- **Dashboard & Reports**: Monthly income vs. expense summaries, category breakdowns, spending trends, and account balance snapshots.
- **CSV Import / Export**: Streamed CSV exports and validated batch CSV transaction imports.

---

## 3. Architecture Diagram

Built as a **modular monolith** to keep domain boundaries clean without premature microservice overhead:

```text
┌──────────────────────────────┐        HTTPS / JSON (Bearer JWT)        ┌───────────────────────────────────────┐
│     React 19 + TypeScript    │ ──────────────────────────────────────▶ │     Spring Boot 4 Modular Monolith    │
│  Vite 8 · Tailwind v4 · TWQ  │ ◀────────────────────────────────────── │                                       │
│  React Router · RHF · Zod    │         RFC 9457 ProblemDetail          │  config/ (Security, CORS, OpenAPI)    │
└──────────────────────────────┘                                         │  common/ (GlobalExceptionHandler)     │
                                                                         │  auth/ · user/ · account/             │
                                                                         │  category/ · transaction/ · budget/   │
                                                                         │  report/                              │
                                                                         └───────────────────┬───────────────────┘
                                                                                             │ JPA / Hibernate (validate)
                                                                                             │ Flyway Migrations
                                                                                             ▼
                                                                         ┌───────────────────────────────────────┐
                                                                         │             PostgreSQL                │
                                                                         │  UUID PKs · NUMERIC(19,2) · Indexes   │
                                                                         └───────────────────────────────────────┘
```

For detailed module conventions, see [ARCHITECTURE.md](./ARCHITECTURE.md).

---

## 4. Technology Choices

| Layer | Technology | Rationale |
| :--- | :--- | :--- |
| **Backend** | Java 21, Spring Boot `4.1.3` | Modern LTS Java, modular Spring Boot 4 starters, strong ecosystem |
| **Security** | Spring Security, BCrypt, `jjwt` `0.13.0` | Stateless JWT access tokens + DB-revocable refresh tokens |
| **Persistence** | Spring Data JPA, PostgreSQL, Flyway | Strict SQL schema versioning (`ddl-auto=validate`) with `open-in-view=false` |
| **API Docs** | `springdoc-openapi-starter-webmvc-ui` `3.0.2` | Live OpenAPI 3 spec & Swagger UI with JWT Bearer testing |
| **Frontend** | React `19.3.1`, TypeScript `~7.0.2`, Vite `8.4.0` | Strict erasable TS, React Compiler (`babel-plugin-react-compiler`), fast builds |
| **FE State & Forms** | TanStack Query, React Router, React Hook Form + Zod | Clear split between server state, URL filter state, and schema-validated forms |
| **UI & Visualization** | Tailwind CSS v4, `lucide-react`, Recharts, Sonner, TanStack Table | Lightweight, open-source SaaS UI tooling |
| **Quality & Testing** | JUnit 5, Mockito, MockMvc, Testcontainers, `oxlint`, Vitest, RTL, MSW | Real PostgreSQL integration tests alongside fast unit/slice tests |

---

## 5. Database ER Diagram

```text
users (1) ────────< (N) refresh_tokens
  │
  ├───────< (N) accounts
  │               │
  │               ├────< (N) transactions [account_id]
  │               └────< (N) transactions [destination_account_id, TRANSFER only]
  │
  ├───────< (N) categories [nullable user_id -> shared system defaults]
  │               │
  │               ├────< (N) transactions [category_id, INCOME/EXPENSE only]
  │               └────< (N) budgets [category_id, NULL = overall monthly budget]
  │
  └───────< (N) budgets
```

Full column definitions, partial unique indexes, `CHECK` constraints, and composite indexes are documented in [DB_SCHEMA.md](./DB_SCHEMA.md).

---

## 6. API Documentation

When the backend is running locally:
- **Swagger UI**: `http://localhost:8080/swagger-ui/index.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

### Core Endpoints (`/api/v1`)

| Domain | Endpoints |
| :--- | :--- |
| **Auth** | `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`, `POST /api/v1/auth/logout` |
| **Accounts** | `GET /api/v1/accounts`, `GET /api/v1/accounts/{accountId}`, `POST /api/v1/accounts`, `PUT /api/v1/accounts/{accountId}`, `DELETE /api/v1/accounts/{accountId}` |
| **Categories** | `/api/v1/categories` |
| **Transactions** | `/api/v1/transactions` (with pagination, sorting, filtering, date range) |
| **Budgets** | `/api/v1/budgets` |

---

## 7. Authentication Approach

- **Dual-token strategy**: Short-lived stateless **JWT access tokens** (`Authorization: Bearer <token>`) paired with opaque UUID **refresh tokens** persisted in PostgreSQL (`refresh_tokens`) with expiry and revocation flags.
- **Filter-level error consistency**: `SecurityConfig` delegates `AuthenticationEntryPoint` (`401`) and `AccessDeniedHandler` (`403`) to `HandlerExceptionResolver`, ensuring security filter failures return the same RFC 9457 `ProblemDetail` JSON as controller errors.
- **Ownership isolation**: Non-owned resources resolve to `404 Not Found` rather than `403` to prevent resource ID enumeration.

---

## 8. Testing Strategy

- **Backend Unit Tests (JUnit 5 + Mockito)**: Isolated tests for service business rules and ownership checks.
- **Backend Web Slice Tests (`@WebMvcTest` + `MockMvc` + `@WithMockUser`)**: Verify HTTP status codes, Bean Validation `fieldErrors`, security rules, and `ProblemDetail` formatting.
- **Backend Integration Tests (Testcontainers PostgreSQL + `@ServiceConnection` + Flyway)**: Verify Flyway migrations, Hibernate `ddl-auto=validate`, and end-to-end API flows against real PostgreSQL.
- **Frontend Tests (Vitest + React Testing Library + MSW)**: Component rendering, mocked API interactions, and user-flow tests.

---

## 9. Local Setup & Docker

### Local Development
1. **Configure environment variables** at the repository root:
   ```powershell
   copy .env.example .env
   ```
   Fill in `POSTGRES_PASSWORD` and a Base64-encoded 256-bit+ `SECRET_KEY`.
2. **Start PostgreSQL** with an empty `expense_manager` database on `localhost:5432`.
3. **Run Backend** (from `backend/`):
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
4. **Run Frontend** (from `frontend/`):
   ```powershell
   npm install
   npm run dev
   ```

### Verification Commands
- **Backend tests** (requires Docker Desktop for Testcontainers): `cd backend` → `.\mvnw.cmd test`
- **Frontend lint, build & tests**: `cd frontend` → `npm run lint`, `npm run build`, `npm run test:run`

### Docker
Containerized setup targets a three-service `docker-compose.yml` (`postgres`, `backend`, `frontend`) configured via `.env`.

---

## 10. CI/CD

Automated GitHub Actions workflow pipeline:
`Push / Pull Request → Build → Backend tests (Testcontainers) → Frontend lint/build/tests → Docker build`.

---

## 11. Screenshots

*Application screenshots will be placed here.*

---

## 12. Engineering Trade-offs

- **Modular Monolith over Microservices**: Strong package boundaries without distributed transaction, network latency, or deployment complexity.
- **Shared System Categories (`user_id IS NULL`) vs. Per-User Seeding**: Avoids duplicating default rows for every signup while keeping custom user categories isolated; requires guarding `is_system = true` rows against user edits/deletes.
- **Derived Budget Calculations vs. Stored Totals**: Computing `spent` and `remaining` via PostgreSQL `SUM` over `transactions` guarantees accuracy after backdated edits/deletes, trading trivial SQL aggregation work for zero sync bugs.
- **Optimistic Locking (`@Version`) vs. Pessimistic Locking**: Prevents silent lost updates on concurrent account balance changes without holding long DB row locks.
- **`LocalDate` for `transaction_date`**: Avoids timezone boundary bugs across monthly budgets and date-range filters while keeping `created_at`/`updated_at` timestamps for audit ordering.

---

## 13. Future Improvements

- Recurring transactions scheduler (`recurring_transactions`)
- Refresh token rotation with multi-device session management
- Redis caching for read-heavy report summaries
- Rate limiting, Spring Boot Actuator health/metrics endpoints, and automated cloud deployment
