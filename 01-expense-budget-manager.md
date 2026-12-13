# Project 1 — Expense & Budget Manager

## 1. Purpose

Build a production-quality personal finance application to learn the foundations of modern full-stack development by building rather than studying technologies in isolation.

The project should demonstrate:

- Java 21+
- Spring Boot
- Spring Security
- REST API design
- PostgreSQL
- JPA/Hibernate
- React
- TypeScript
- Docker
- automated testing
- CI/CD basics
- production-oriented architecture

This is the foundation project. Keep the architecture clean but avoid premature microservices.

---

## 2. Product Vision

A user can manage:

- accounts
- income
- expenses
- categories
- budgets
- recurring transactions
- monthly summaries
- reports
- CSV import/export

The application should feel like a small SaaS product, not a tutorial CRUD application.

---

## 3. Core User Roles

Start with:

- USER
- ADMIN

USER:
- manage own financial data
- create/update/delete transactions
- manage categories
- create budgets
- view reports

ADMIN:
- manage users
- view system-level information

---

## 4. MVP Scope

Build in this order:

### 4.1 Authentication
- registration
- login
- logout/token invalidation strategy
- password hashing
- JWT/access token
- refresh token
- role-based authorization

### 4.2 Accounts
- create account
- update account
- deactivate account
- account balance

Examples:
- Cash
- Bank
- Credit Card
- Savings

### 4.3 Categories
- income categories
- expense categories
- user-defined categories

### 4.4 Transactions
- income
- expense
- transfer
- date
- amount
- account
- category
- description
- notes

Add:
- pagination
- sorting
- filtering
- date-range filtering

### 4.5 Budgets
- monthly budget
- category budget
- amount spent
- remaining amount
- budget exceeded indicator

### 4.6 Dashboard
Show:
- current balance
- income this month
- expenses this month
- savings
- budget usage
- recent transactions

### 4.7 Reports
- monthly income vs expense
- category breakdown
- spending trend
- account balances

### 4.8 CSV
- import transactions
- export transactions

---

## 5. Database Design

Start with an ER diagram before coding.

Initial entities:

```text
User
Account
Category
Transaction
Budget
RefreshToken
```

Possible relationships:

```text
User 1 ---- N Account
User 1 ---- N Category
User 1 ---- N Transaction
User 1 ---- N Budget
Account 1 - N Transaction
Category 1 - N Transaction
```

Decide explicitly:
- primary keys
- foreign keys
- unique constraints
- indexes
- audit fields
- soft delete vs hard delete

Do not blindly map every object to a database table.

---

## 6. Backend Architecture

Use a modular monolith.

Suggested structure:

```text
backend/
└── src/main/java/
    └── .../
        ├── auth/
        ├── user/
        ├── account/
        ├── category/
        ├── transaction/
        ├── budget/
        ├── report/
        ├── common/
        └── config/
```

Inside each module:

```text
controller/
service/
repository/
dto/
entity/
mapper/
```

Keep controllers thin.

Business rules belong in services/domain logic.

---

## 7. API Design

Design the API before implementing it.

Example:

```text
POST   /api/auth/register
POST   /api/auth/login
POST   /api/auth/refresh

GET    /api/accounts
POST   /api/accounts
PUT    /api/accounts/{id}

GET    /api/categories
POST   /api/categories

GET    /api/transactions
POST   /api/transactions
GET    /api/transactions/{id}
PUT    /api/transactions/{id}
DELETE /api/transactions/{id}

GET    /api/budgets
POST   /api/budgets

GET    /api/reports/monthly
GET    /api/reports/categories

GET    /api/dashboard
```

Define:
- request DTOs
- response DTOs
- validation rules
- error format
- pagination format
- authentication requirements

Use OpenAPI/Swagger.

---

## 8. Important Backend Concepts to Learn Through the Project

Do not stop at CRUD.

Implement and understand:

- DTO vs Entity
- validation
- global exception handling
- pagination
- sorting
- filtering
- transactions
- optimistic locking where appropriate
- JPA relationships
- N+1 query problem
- database indexes
- transaction boundaries
- auditing
- secure password storage
- JWT authentication
- authorization
- API versioning basics

---

## 9. Frontend Architecture

Use:

```text
React
TypeScript
React Router
TanStack Query
```

Suggested structure:

```text
frontend/
└── src/
    ├── components/
    ├── pages/
    ├── layouts/
    ├── features/
    │   ├── auth/
    │   ├── accounts/
    │   ├── transactions/
    │   ├── budgets/
    │   └── reports/
    ├── services/
    ├── hooks/
    ├── types/
    └── utils/
```

Avoid putting the entire application into a single global state store.

Use server-state tooling for API data.

---

## 10. UI Pages

Build:

```text
Login
Register
Dashboard
Accounts
Transactions
Transaction Details
Categories
Budgets
Reports
Profile
Admin Users
```

Make responsive layouts.

Include:
- loading states
- empty states
- error states
- form validation
- confirmation dialogs
- pagination

---

## 11. Testing

Backend:

- unit tests
- service tests
- controller/API tests
- repository/integration tests
- Testcontainers with PostgreSQL

Frontend:

- component tests
- API mocking
- important user-flow tests

At minimum test:

```text
Register
Login
Create transaction
Update transaction
Delete transaction
Budget calculation
Monthly report
Authorization
```

---

## 12. Docker

Create:

```text
docker-compose.yml
```

Services initially:

```text
frontend
backend
postgres
```

Later add Redis if there is a real use case.

Do not add infrastructure just for decoration.

---

## 13. CI/CD

Use GitHub Actions.

Pipeline:

```text
Push / Pull Request
        ↓
Build
        ↓
Backend tests
        ↓
Frontend tests
        ↓
Static checks
        ↓
Docker build
```

Later deploy automatically.

---

## 14. Production Improvements

After MVP:

- Redis caching
- rate limiting
- structured logging
- Actuator
- metrics
- database migrations with Flyway
- secure environment configuration
- API documentation
- health checks

---

## 15. Portfolio Requirements

README must include:

1. Problem
2. Features
3. Architecture diagram
4. Technology choices
5. Database ER diagram
6. API documentation
7. Authentication approach
8. Testing strategy
9. Docker setup
10. CI/CD
11. Screenshots
12. Trade-offs
13. Future improvements

Do not describe it as a simple expense tracker.

Describe the engineering decisions.

---

## 16. Definition of Done

The project is done when:

- application works locally with one Docker Compose command
- authentication works securely
- CRUD is complete
- filtering/pagination work
- dashboard/reporting works
- backend has meaningful automated tests
- frontend has important flow tests
- CI passes
- API is documented
- README explains architecture
- application can be deployed

---

## 17. Learning Rule

When blocked:

1. Identify the exact problem.
2. Search official documentation/examples.
3. Understand why the solution works.
4. Implement it.
5. Write a small test.
6. Continue.

Do not watch hours of tutorials before building.

---

## 18. Next Project Trigger

Move to Project 2 only after you are comfortable explaining:

- REST API design
- Spring Security
- JPA relationships
- SQL indexes
- transactions
- React + TypeScript structure
- Docker
- testing
- CI/CD

