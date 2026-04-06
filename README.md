# Finance Dashboard Backend

A production-quality REST API backend for a finance dashboard system, built with **Java 17 + Spring Boot 3 + Spring Security (JWT) + H2/MySQL + JPA**.

---

## Table of Contents
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Default Credentials](#default-credentials)
- [API Reference](#api-reference)
- [Role-Based Access Control](#role-based-access-control)
- [Design Decisions & Assumptions](#design-decisions--assumptions)
- [Project Structure](#project-structure)

---

## Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Language    | Java 17                           |
| Framework   | Spring Boot 3.2                   |
| Security    | Spring Security + JWT (JJWT 0.11) |
| Database    | H2 (dev/test) / MySQL (prod)      |
| ORM         | Spring Data JPA / Hibernate       |
| Validation  | Jakarta Bean Validation           |
| Testing     | JUnit 5 + Mockito                 |
| Build       | Maven                             |

---

## Architecture

```
controller/   → HTTP layer: receives requests, delegates to services, returns responses
service/      → Business logic: transactions, users, dashboard aggregations
repository/   → Data access: JPA repositories with custom JPQL queries
entity/       → JPA entities: User, Transaction
dto/          → Request/Response shapes, keeps entities off the wire
security/     → JWT filter, UserDetailsService, SecurityConfig, AuthEntryPoint
exception/    → Custom exception types + GlobalExceptionHandler
config/       → DataSeeder (seeds demo data on startup)
```

All API responses follow a consistent envelope:

```json
{
  "success": true,
  "message": "Success",
  "data": { ... },
  "timestamp": "2026-04-06T10:00:00"
}
```

---

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+
- (Optional) MySQL 8+ for persistent storage

### Run with H2 (zero setup)

```bash
git clone <repo-url>
cd finance-dashboard
mvn spring-boot:run
```

App starts on **http://localhost:8081**
H2 Console: **http://localhost:8081/h2-console** (URL: `jdbc:h2:mem:financedb`, user: `sa`, pass: empty)

### Switch to MySQL

```properties
# In application.properties, uncomment:
spring.datasource.url=jdbc:mysql://localhost:3306/finance_db?createDatabaseIfNotExist=true
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=yourpassword
spring.jpa.database-platform=org.hibernate.dialect.MySQL8Dialect
spring.jpa.hibernate.ddl-auto=update
```

### Run Tests

```bash
mvn test
```

---

## Default Credentials

Seeded automatically on startup:

| Email                   | Password    | Role    |
|-------------------------|-------------|---------|
| admin@finance.com       | admin123    | ADMIN   |
| analyst@finance.com     | analyst123  | ANALYST |
| viewer@finance.com      | viewer123   | VIEWER  |

---

## API Reference

### 1. Auth

| Method | Endpoint             | Body fields                          | Auth |
|--------|----------------------|--------------------------------------|------|
| POST   | /api/auth/register   | name, email, password, role?         | No   |
| POST   | /api/auth/login      | email, password                      | No   |

Login response includes a `token`. Use it as:
```
Authorization: Bearer <token>
```

---

### 2. Transactions

| Method | Endpoint                   | Roles Allowed          |
|--------|----------------------------|------------------------|
| GET    | /api/transactions          | VIEWER, ANALYST, ADMIN |
| GET    | /api/transactions/{id}     | VIEWER, ANALYST, ADMIN |
| POST   | /api/transactions          | ANALYST, ADMIN         |
| PUT    | /api/transactions/{id}     | ANALYST, ADMIN         |
| DELETE | /api/transactions/{id}     | ANALYST, ADMIN         |

**GET /api/transactions** — query params (all optional):

| Param    | Type            | Example        |
|----------|-----------------|----------------|
| type     | INCOME/EXPENSE  | ?type=INCOME   |
| category | string          | ?category=Rent |
| from     | ISO date        | ?from=2026-01-01 |
| to       | ISO date        | ?to=2026-04-30 |
| page     | int (default 0) | ?page=1        |
| size     | int (default 10)| ?size=20       |
| sortBy   | field (default: date) | ?sortBy=amount |
| sortDir  | asc/desc        | ?sortDir=asc   |

**POST/PUT body:**
```json
{
  "amount": 5000.00,
  "type": "INCOME",
  "category": "Salary",
  "date": "2026-04-01",
  "note": "Monthly salary"
}
```

> DELETE is a **soft delete** — sets `deleted=true`, never removes the record.

---

### 3. Dashboard Summary

All require authentication (any role).

| Method | Endpoint              | Returns                                    |
|--------|-----------------------|--------------------------------------------|
| GET    | /api/summary          | Full snapshot (totals, categories, trends) |
| GET    | /api/summary/income   | Total income (Double)                      |
| GET    | /api/summary/expense  | Total expense (Double)                     |
| GET    | /api/summary/balance  | Net balance (Double)                       |

**GET /api/summary** response shape:
```json
{
  "totalIncome": 11600.00,
  "totalExpense": 1800.00,
  "netBalance": 9800.00,
  "incomeByCategory": { "Salary": 9800.00, "Freelance": 2000.00 },
  "expenseByCategory": { "Rent": 450.00, "Groceries": 200.00 },
  "monthlyTrends": [
    { "year": 2026, "month": 3, "monthName": "MARCH",
      "income": 5000.0, "expense": 800.0, "net": 4200.0 }
  ],
  "recentActivity": [
    { "id": 10, "amount": 600.0, "type": "EXPENSE",
      "category": "Dining", "date": "2026-04-05", "note": "Team dinner" }
  ]
}
```

---

### 4. Users (ADMIN only)

| Method | Endpoint        | Description           |
|--------|-----------------|-----------------------|
| GET    | /api/users      | List all users        |
| GET    | /api/users/{id} | Get user by ID        |
| PUT    | /api/users/{id} | Update name/role/status |
| DELETE | /api/users/{id} | Deactivate user       |

**PUT body** (all fields optional):
```json
{
  "name": "New Name",
  "role": "ANALYST",
  "active": true
}
```

---

## Role-Based Access Control

| Endpoint                      | VIEWER | ANALYST | ADMIN |
|-------------------------------|--------|---------|-------|
| POST /api/auth/*              | ✅     | ✅      | ✅    |
| GET  /api/transactions/**     | ✅     | ✅      | ✅    |
| POST /api/transactions        | ❌     | ✅      | ✅    |
| PUT  /api/transactions/{id}   | ❌     | ✅      | ✅    |
| DELETE /api/transactions/{id} | ❌     | ✅      | ✅    |
| GET  /api/summary/**          | ✅     | ✅      | ✅    |
| /api/users/**                 | ❌     | ❌      | ✅    |

Enforced at two layers:
1. URL rules in `SecurityConfig` (coarse-grained)
2. `@PreAuthorize` on each controller method (fine-grained, defense-in-depth)

---

## Design Decisions & Assumptions

**Soft Deletes** — Both users and transactions use `deleted`/`active` flags instead of physical removal. This preserves audit history and allows recovery.

**H2 as default** — Zero setup required. One config change switches to MySQL.

**Consistent response envelope** — Every response is `ApiResponse<T>` with `success`, `message`, `data`, `timestamp`. Frontend gets a uniform contract.

**Validation at two levels** — DTO annotations reject bad input at the HTTP layer. Service layer throws typed exceptions (`ResourceNotFoundException`, `DuplicateResourceException`) caught by `GlobalExceptionHandler`.

**User implements UserDetails** — Avoids a separate wrapper object and keeps the security integration clean.

**What was intentionally skipped** — Refresh tokens (24h JWT is sufficient for assessment), email verification, rate limiting, dedicated audit log table.

---

## Project Structure

```
src/
├── main/java/com/finance/dashboard/
│   ├── DashboardApplication.java
│   ├── config/        DataSeeder.java
│   ├── controller/    Auth, Transaction, Summary, User
│   ├── dto/           Request/Response objects + ApiResponse wrapper
│   ├── entity/        User, Transaction, Role, TransactionType
│   ├── exception/     AppExceptions + GlobalExceptionHandler
│   ├── repository/    UserRepository, TransactionRepository
│   ├── security/      JwtUtils, JwtAuthFilter, SecurityConfig,
│   │                  UserDetailsServiceImpl, AuthEntryPoint
│   └── service/       Auth, User, Transaction, Dashboard
└── test/              TransactionServiceTest (JUnit 5 + Mockito)
```
