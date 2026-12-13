# AGENTS.md — Expense & Budget Manager

Project context and current implementation status for AI coding assistants (GitHub Copilot, OpenAI Codex, Claude Code, Gemini, etc.).
- Product specification & learning roadmap: [01-expense-budget-manager.md](./01-expense-budget-manager.md)
- Architectural standards & tech stack guide: [ARCHITECTURE.md](./ARCHITECTURE.md)
- Database schema specification (existing + remaining entities): [DB_SCHEMA.md](./DB_SCHEMA.md)

---

## 1. Project Overview

A production-oriented personal finance SaaS application built as a **modular monolith** (avoid premature microservices).

- **Roles**: `USER` (manage own accounts, categories, transactions, budgets, reports) and `ADMIN` (manage users, view system-level info).
- **MVP Build Order** (from `01-expense-budget-manager.md`):
  1. Authentication
  2. Accounts
  3. Categories
  4. Transactions (income, expense, transfer + pagination/sorting/filtering)
  5. Budgets
  6. Dashboard
  7. Reports
  8. CSV import/export

---

## 2. Tech Stack & Tooling

### Backend (`backend/`)
- **Language / Framework**: Java 21, Spring Boot `4.1.3` (Maven Wrapper `mvnw` / `mvnw.cmd`)
- **Modules / Starters**: Spring WebMVC, Spring Data JPA, Spring Security, Spring Validation, Spring Boot Flyway (`spring-boot-starter-flyway` + `flyway-database-postgresql`), `springdoc-openapi-starter-webmvc-ui` `3.0.2`, Lombok, PostgreSQL driver, `jjwt` `0.13.0`
- **Database**: PostgreSQL (`jdbc:postgresql://localhost:5432/expense_manager`), Flyway migrations enabled (`spring.flyway.baseline-on-migrate=true`), `spring.jpa.hibernate.ddl-auto=validate`, `spring.jpa.open-in-view=false`
- **Testing**: JUnit 5, Mockito, MockMvc (`spring-boot-starter-webmvc-test`, `spring-boot-starter-security-test`), Testcontainers PostgreSQL (`spring-boot-testcontainers`, `org.testcontainers:testcontainers-junit-jupiter`, `org.testcontainers:testcontainers-postgresql`)
- **Configuration**: `backend/src/main/resources/application.properties` reads env vars (root `.env` keys: `POSTGRES_PASSWORD`, `SECRET_KEY`, `TOKEN_EXPIRATION_TIME`, `REFRESH_TOKEN_EXPIRATION_DAYS`)

### Frontend (`frontend/`)
- **Stack**: React `19.3.1`, TypeScript `~7.0.2`, Vite `8.4.0` (`@vitejs/plugin-react`, `@rolldown/plugin-babel`, `babel-plugin-react-compiler`), Tailwind CSS v4 (`@tailwindcss/vite` + `tailwindcss` + `clsx` + `tailwind-merge`)
- **Installed Libraries**: `react-router`, `@tanstack/react-query` (+ devtools), `@tanstack/react-table`, `axios`, `react-hook-form`, `zod`, `@hookform/resolvers`, `lucide-react`, `recharts`, `sonner`
- **Testing & Linting**: `oxlint` (`^1.94.0`) via `.oxlintrc.json`; `vitest`, `@testing-library/react`, `@testing-library/jest-dom`, `@testing-library/user-event`, `jsdom`, `msw`
- **Pending UI CLI Init**: `npx shadcn@latest init` (when ready to scaffold `shadcn/ui` components)

### Infrastructure & CI/CD
- **Planned (not yet created)**: `docker-compose.yml` (`frontend`, `backend`, `postgres`), GitHub Actions CI/CD, Actuator, root `README.md`

---

## 3. Repository Structure & Conventions

```text
expense-manager/
├── 01-expense-budget-manager.md   # Product spec, architecture & Definition of Done
├── ARCHITECTURE.md                # Persistent engineering, API, DB & React/TS guidelines
├── DB_SCHEMA.md                   # Complete PostgreSQL schema design (V1 + remaining tables)
├── AGENTS.md                      # AI agent context & live work-done tracker (this file)
├── README.md                      # Portfolio README (architecture, DB ER, API, trade-offs, setup)
├── .gitignore                     # Ignores .env*, IDE files, logs, build artifacts
├── .env                           # Local env vars (DO NOT read/commit secret values)
├── .env.example                   # Safe template of required env keys
├── backend/
│   ├── pom.xml
│   └── src/
│       ├── main/java/com/expensemanager/
│       │   ├── ExpenseManagerApplication.java
│       │   ├── auth/              # /api/v1/auth/**, RefreshToken, JWTService, InvalidRefreshTokenException
│       │   ├── user/              # User entity, Role enum, registration, UserDTO
│       │   ├── account/           # /api/v1/accounts/** CRUD (soft delete), Account (@Version), AccountType enum
│       │   ├── category/          # Category entity, CategoryType enum, CategoryRepository, CategoryController scaffold
│       │   ├── transaction/       # Transaction entity, TransactionType enum, TransactionRepository, TransactionController scaffold
│       │   ├── budget/            # Budget entity, BudgetRepository, BudgetController scaffold
│       │   ├── common/            # GlobalExceptionHandler (ProblemDetail), ResourceNotFoundException, EMUtils
│       │   └── config/
│       │       ├── openapi/       # OpenApiConfig (Swagger + Bearer JWT scheme)
│       │       └── security/      # SecurityConfig (CORS, stateless JWT, HandlerExceptionResolver), JwtAuthenticationFilter
│       ├── main/resources/
│       │   ├── application.properties
│       │   └── db/migration/
│       │       ├── V1__init_auth_and_accounts.sql
│       │       ├── V2__add_account_version_and_categories.sql
│       │       ├── V3__create_transactions.sql
│       │       └── V4__create_budgets.sql
│       └── test/
│           ├── java/com/expensemanager/
│           │   ├── ExpenseManagerApplicationTests.java      # Full integration test (Testcontainers)
│           │   ├── support/                               # TestcontainersConfiguration, AbstractIntegrationTest
│           │   ├── auth/controller/AuthControllerTest.java
│           │   ├── account/controller/AccountControllerTest.java
│           │   ├── account/service/AccountServiceImplTest.java
│           │   └── user/service/UserServiceImplTest.java
│           └── resources/
│               └── application-test.properties
└── frontend/
    ├── package.json
    ├── vite.config.ts             # React, Tailwind v4, React Compiler, @ alias, Vitest jsdom config
    ├── tsconfig.json
    ├── tsconfig.app.json
    └── src/
        ├── main.tsx               # QueryClientProvider, BrowserRouter, Toaster, ReactQueryDevtools
        ├── App.tsx                # Router placeholder
        ├── App.test.tsx           # Smoke test (Vitest + RTL)
        ├── index.css              # Tailwind v4 import
        ├── lib/                   # queryClient.ts
        ├── test/                  # setup.ts (jest-dom + RTL cleanup)
        ├── types/                 # account-types.ts, account.ts
        ├── components/            # Empty scaffold
        ├── features/              # Empty scaffold
        ├── layouts/               # Empty scaffold
        ├── pages/                 # Empty scaffold
        ├── services/              # Empty scaffold
        └── utils/                 # Empty scaffold
```

### Key Coding Conventions
- **Backend modular monolith**: Feature packages (`auth`, `user`, `account`, `category`, `transaction`, `budget`, `report`, `common`, `config`), each with `controller/`, `service/`, `repository/`, `dto/`, `entity/`, `exception/` (and `mapper/` as complexity grows).
- **API versioning & responses**: All controllers use `/api/v1/...`. Creation endpoints return `201 Created`; errors follow RFC 9457 `ProblemDetail` via `GlobalExceptionHandler`.
- **Thin controllers, rich services**: Validate DTOs (`@Valid`) in controllers; keep business logic and ownership checks in `@Transactional` services. Never expose JPA entities directly.
- **JPA & Flyway**: `ddl-auto=validate` requires Flyway migration scripts (`db/migration/V{n}__*.sql`) to match JPA entities. Use UUID PKs, `BigDecimal(19, 2)` for money, and `spring.jpa.open-in-view=false`.
- **Frontend TypeScript (`frontend/tsconfig.app.json`)**: `erasableSyntaxOnly: true` and `verbatimModuleSyntax: true` are enabled—use `as const` objects instead of `enum` and `import type` for type-only imports.

---

## 4. Work Done Status (Codebase Audit)

| Area | Spec Target (MVP) | Status | Implemented Details & Gaps |
| :--- | :--- | :--- | :--- |
| **Auth** | Register, login, refresh, logout, JWT, RBAC | **Backend Core Done** | `AuthController` (`/api/v1/auth/register` returning `201`, `/login`, `/refresh`, `/logout`), stateless JWT (`JWTService`, `JwtAuthenticationFilter` with SLF4J logging), DB-backed `RefreshToken` (`refresh_tokens`), `InvalidRefreshTokenException`, BCrypt, `SecurityConfig` (CORS enabled for `localhost:5173`, `@EnableMethodSecurity`, 401/403 delegated to `GlobalExceptionHandler`). **Missing**: role-specific admin endpoint tests, refresh token rotation on `/refresh`. |
| **Users** | User entity, registration, Profile & Admin Users | **Partial (Registration only)** | `User` entity & `UserServiceImpl.register`. **Missing**: `UserController` (`/api/v1/users/me`, `/api/v1/admin/users/**`). |
| **Accounts** | Create, update, deactivate, balance | **Backend Core Done / FE Types Only** | `AccountController` (`/api/v1/accounts` GET, GET `/{accountId}`, POST returning `201`, PUT `/{accountId}`, DELETE `/{accountId}` soft-deactivate), `@Version` added to `Account` (`V2`). Ownership checks in `AccountServiceImpl`. Frontend `account.ts` & `account-types.ts` aligned with `AccountDTO`. **Missing**: active-only filter/pagination, frontend UI & API integration. |
| **Categories** | Income, expense, user-defined categories | **Schema, Entity & Scaffolds Done** | `V2__add_account_version_and_categories.sql` (Shared System Rows: `user_id IS NULL` + `is_system = TRUE`), `Category`, `CategoryType`, `CategoryRepository`, `CategoryController` scaffold created. **Missing**: DTOs, mapper, `CategoryService`, endpoints, tests, frontend UI. |
| **Transactions** | Income, expense, transfer, pagination, sort, filter, date-range | **Schema, Entity & Scaffolds Done** | `V3__create_transactions.sql`, `Transaction` (`@Enumerated(EnumType.STRING)`), `TransactionType`, `TransactionRepository`, `TransactionController` scaffold created. **Missing**: DTOs, mapper, `TransactionService`, specifications/filtering/pagination, endpoints, tests, frontend UI. |
| **Budgets** | Monthly/category budgets, spent, remaining, exceeded | **Schema, Entity & Scaffolds Done** | `V4__create_budgets.sql` (`CREATE UNIQUE INDEX` partial indexes), `Budget`, `BudgetRepository`, `BudgetController` scaffold created. **Missing**: DTOs, SQL spent aggregation, `BudgetService`, endpoints, tests, frontend UI. |
| **Dashboard & Reports** | Balances, monthly summaries, category breakdown, trends | **Design Defined / Not Coded** | Aggregation strategy documented in [DB_SCHEMA.md](./DB_SCHEMA.md) & [ARCHITECTURE.md](./ARCHITECTURE.md). Backend & frontend not started. |
| **CSV** | Import & export transactions | **Not Started** | Not started. |
| **Error Handling, Migrations & API Docs** | Global `@RestControllerAdvice`, Flyway, OpenAPI/Swagger | **Done (Baseline)** | `GlobalExceptionHandler` (`ProblemDetail` + `fieldErrors`), Flyway `V1__init_auth_and_accounts.sql` (`ddl-auto=validate`), and `OpenApiConfig` (`/swagger-ui/index.html`, `/v3/api-docs` with JWT Bearer auth) configured. |
| **Frontend UI** | Auth, Dashboard, Accounts, Transactions, Categories, Budgets, Reports, Profile, Admin | **Foundation Wired / Pages Pending** | Vite + React 19 + TS + Tailwind v4 + Vitest + QueryClientProvider + BrowserRouter + Sonner wired (`lint`, `build`, and `test:run` passing). `account.ts` & `account-types.ts` ready; `shadcn` init, `apiClient`, and feature pages not started. |
| **Testing** | Unit, controller, Testcontainers + FE tests | **BE Configured (Unverified) / FE Baseline Passing** | Backend: `TestcontainersConfiguration`, `AbstractIntegrationTest`, unit & MockMvc tests compiled (`test-compile` passed; full `mvnw test` run was canceled). Frontend: Vitest + RTL wired with `src/App.test.tsx` passing (`npm run test:run`). |
| **Docker / CI / Docs** | `docker-compose.yml`, GitHub Actions, root `README.md` | **Docs Created / Infra Pending** | [ARCHITECTURE.md](./ARCHITECTURE.md), [DB_SCHEMA.md](./DB_SCHEMA.md), and portfolio [README.md](./README.md) created. `docker-compose.yml` and GitHub Actions CI workflow not yet created. |

---

## 5. Known Issues & Cleanup Backlog

1. **`AccountServiceImpl` user lookup duplication**: `AccountServiceImpl` fetches the authenticated `User` directly via `SecurityContextHolder` + `UserRepository`. Extract a shared `CurrentUserProvider` helper in `common/security` before building `category`, `transaction`, and `budget`.
2. **`BaseAuditableEntity` extraction**: `User` and `Account` currently duplicate `createdAt` / `updatedAt` `@PrePersist` / `@PreUpdate` hooks. Extract into a `@MappedSuperclass` before adding new entities.
3. **Test verification pending**: Run `.\mvnw.cmd test` in `backend/` (with Docker Desktop running for Testcontainers) to verify the unit, MockMvc, and integration test suite end-to-end.
4. **Refresh token rotation / multi-device policy**: `RefreshTokenService.createRefreshToken` currently deletes all existing refresh tokens for a user on login (single active session) and does not rotate the refresh token on `/refresh`. Decide whether to keep single-session or support multi-device rotation.

---

## 6. Commands & Verification

### Backend (run in `backend/`)
- Compile: `.\mvnw.cmd compile` (Windows) / `./mvnw compile` (Unix)
- Compile tests: `.\mvnw.cmd test-compile`
- Run full test suite (requires Docker for Testcontainers): `.\mvnw.cmd test`
- Run dev server (requires PostgreSQL + `.env` variables): `.\mvnw.cmd spring-boot:run`
- Swagger UI (when running): `http://localhost:8080/swagger-ui/index.html`

### Frontend (run in `frontend/`)
- Install deps: `npm install`
- Dev server: `npm run dev`
- Typecheck & production build: `npm run build` (`tsc -b && vite build`)
- Lint: `npm run lint` (`oxlint`)
- Tests: `npm run test` (watch) / `npm run test:run` (single run)

---

## 7. Guidelines for AI Agents

- **Respect user coding preferences**: When the user asks for design, schema, or guidance only, **do not write or edit application code** until explicitly asked.
- **Respect build order & MVP scope**: Follow [01-expense-budget-manager.md](./01-expense-budget-manager.md), [ARCHITECTURE.md](./ARCHITECTURE.md), and [DB_SCHEMA.md](./DB_SCHEMA.md).
- **Keep `AGENTS.md` current**: Update Sections 2, 4, and 5 whenever modules, dependencies, endpoints, or tests change.
- **Protect secrets**: Never print, copy, or commit secret values from `.env`.
