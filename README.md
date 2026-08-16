# AI Expense Manager

A production-oriented portfolio application for personal expense management, built with Java 21, Maven, JDBC, MySQL, and the Gemini API.

## Current milestone

Milestone 1 establishes the project foundation only: Maven configuration, Java 21, database migration scaffolding, application configuration, logging, and documentation. No business logic has been implemented.

## Technology stack

- Java 21
- Maven
- JDBC with HikariCP connection pooling
- MySQL
- Flyway database migrations
- SLF4J and Logback
- Gemini API integration (planned)
- JUnit 5 and AssertJ

## Architecture

The application will be a modular monolith using clean layers:

```text
presentation → application → domain ← infrastructure
```

The domain defines repository contracts. JDBC/MySQL and Gemini implementations remain in infrastructure so business rules do not depend on external systems.

## Planned milestones

1. Foundation and project configuration — complete
2. Core domain and database persistence
3. User, account, category, and transaction workflows
4. Reporting and budget management
5. Gemini-assisted transaction drafts and insights
6. Phase 2: recurring transactions and receipt management

## Local setup

1. Copy `.env.example` to `.env` and replace placeholder values.
2. Create a MySQL database and application user matching your local configuration.
3. Run `mvn clean verify`.

Environment variables are intentionally not committed. The runtime configuration is in `src/main/resources/application.properties` and will read sensitive values from the environment when persistence is implemented.

## Database migrations

Flyway SQL migrations belong in `src/main/resources/db/migration`. Migration filenames follow this pattern:

```text
V001__initial_schema.sql
V002__seed_system_categories.sql
```

## Phase 2 scope

- Receipt management
- Recurring transactions


## Gemini AI

The console includes an AI Assistant for spending insights. Configure `GEMINI_API_KEY` and optionally `GEMINI_MODEL` in the environment. The default model is `gemini-2.5-flash`. API keys are never stored in source control.
