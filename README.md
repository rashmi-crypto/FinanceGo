# FinanceGo

> A privacy-first personal finance tracker. Your money data stays yours.

![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-8-blue)
![Build](https://img.shields.io/badge/build-Maven-red)
![Status](https://img.shields.io/badge/status-in%20development-yellow)

FinanceGo is a RESTful backend for tracking **income, expenses, savings, and investments** in one place. It is built with a privacy-first mindset: minimal data collection, secure authentication, and no third-party data sharing.

This repository currently contains the **backend API**. A web frontend (React or Angular) and a possible Android client are planned for later phases.
**Current status:** authentication, accounts, categories and transactions work end to end. Amounts and notes are **not yet encrypted**. Per-user encryption is
the next major phase.

---

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
- [Configuration](#configuration)
- [API Overview](#api-overview)
- [Testing](#testing)
- [Roadmap](#roadmap)
- [Project Structure](#project-structure)
- [What I'm Learning](#what-im-learning)
- [License](#license)

---

## Features

Status key: ✅ done · 🚧 in progress · 🗓️ planned
| Feature | Status |
|---|---|
| Project setup and MySQL connection | ✅ |
| User registration and login | ✅ |
| JWT authentication with Spring Security | ✅ |
| Accounts (CRUD, owner-scoped) | ✅ |
| Categories (create, list, delete with fallback) | ✅ |
| Transactions (CRUD, date-range filter) | ✅ |
| Validation and global exception handling | ✅ |
| Database migrations (Flyway) | 🚧 |
| Per-user encryption of amounts and notes | 🗓️ |
| Recovery key and password change | 🗓️ |
| Monthly summaries and reports | 🗓️ |
| Pagination and sorting | 🗓️ |
| Savings goals and investment tracking | 🗓️ |

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4 |
| Persistence | Spring Data JPA (Hibernate) |
| Security | Spring Security |
| Database | MySQL |
| Build tool | Maven |
| Testing | JUnit 5, Mockito |

## Architecture

FinanceGo follows a classic **layered architecture** so each part has one clear responsibility:

```
Client  →  Controller  →  Service  →  Repository  →  MySQL
              │              │            │
             DTOs      Business logic   JPA entities
```

- **Controller layer**: exposes REST endpoints and handles HTTP concerns only.
- **Service layer**: contains business rules and transactions.
- **Repository layer**: data access through Spring Data JPA.
- **DTOs**: separate API request/response shapes from database entities.
- **Dependency Injection**: constructor injection throughout, which keeps classes easy to test.

## Getting Started

### Prerequisites

- JDK 25
- Maven 3.9+
- MySQL 8+

### Setup

```bash
# 1. Clone the repository
git clone https://github.com/rashmi-crypto/FinanceGo.git
cd FinanceGo

# 2. Create the database
mysql -u root -p -e "CREATE DATABASE financego;"

# 3. Configure credentials (see Configuration below)

# 4. Run the application
./mvnw spring-boot:run
```

The API starts at `http://localhost:8080`.

## Configuration

The database URL and username are set in `src/main/resources/application.properties`.
Secrets are read from environment variables so they never get committed.

| Variable | Description | Example |
|---|---|---|
| `DB_PASSWORD` | Password for the MySQL user in `application.properties` | `your_password` |
| `JWT_SECRET` | Token signing key, at least 32 random characters | `a-long-random-string` |

> **Never commit real passwords or secrets.**

## API Overview

All endpoints except `/api/auth/**` need the header `Authorization: Bearer <token>`.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create a user |
| POST | `/api/auth/login` | Log in and receive a token |
| GET, POST | `/api/accounts` | List, create accounts |
| PUT, DELETE | `/api/accounts/{id}` | Update, delete (blocked while it has transactions) |
| GET, POST | `/api/categories` | List, create categories |
| DELETE | `/api/categories/{id}` | Delete (its transactions move to "Uncategorized") |
| GET | `/api/transactions?from=&to=` | List, optional date range (`YYYY-MM-DD`) |
| POST | `/api/transactions` | Add income or expense |
| PUT, DELETE | `/api/transactions/{id}` | Update, delete |

Planned: `GET /api/summary/monthly` (income vs. expense summary).

## Testing

- **Unit tests** for the service layer with JUnit 5 and Mockito, no database needed.
- **Repository tests** (`@DataJpaTest`) run against the real MySQL database, so
  `DB_PASSWORD` and `JWT_SECRET` must be set.
- **Controller tests** with MockMvc are planned.

## Roadmap

- [x] **Phase 1-3**: Setup, authentication, accounts, categories, transactions
- [ ] **Phase 4**: Flyway migrations, README, OpenAPI documentation
- [ ] **Phase 5**: Per-user encryption of amounts and notes
- [ ] **Phase 6**: Totals computed in Java, recovery key, password change
- [ ] **Phase 7**: Threat model, decision log, Docker support
- [ ] **Phase 8**: Web frontend (React or Angular), optional Android client

## Project Structure

src/main/java/com/rashmi/FinanceGo/
├── controller/
├── service/
├── repository/
├── entity/       # JPA entities
├── dto/
├── config/       # security and JWT filter
└── exception/
```
## Known limitations

- Amounts and notes are stored unencrypted for now.
- Tokens cannot be revoked before they expire (1 hour).
- No rate limiting on login yet.


## What I'm Learning

This is my first full-stack portfolio project, built to practice professional backend engineering: layered architecture, REST design, secure authentication, and test-driven habits with the Spring ecosystem.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

Built by **Rashmi** · [GitHub](https://github.com/rashmi-crypto) 
