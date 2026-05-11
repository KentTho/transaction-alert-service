# Transaction Alert Service

## Problem Solved
The core digital banking platform requires a mechanism to asynchronously monitor transactions and detect suspicious behavior (like high-value transfers) without slowing down the core transaction processing flow.

## Current Implemented Scope
- Scaffolded Spring Boot 4.0.6 project structure.
- Defined Agile and Architecture documentation.
- Configured base properties and Flyway schema for `alert_logs` and `processed_events`.
- Prepared Docker Compose environment for PostgreSQL.
- Added Sprint 1A domain model foundations:
  - JPA entities for `alert_logs` and `processed_events`.
  - Enums for transaction, alert, severity, alert status, and processing status values.
  - `TransactionEvent` DTO and response DTO contracts.
  - Repository interfaces for alert logs and processed events.
  - `AlertMapper` for converting alert logs to alert responses.
  - Service contracts/interfaces for event processing, idempotency, alert access, and rule evaluation.
  - Lightweight validation and mapper tests.
- Added Sprint 1B-1 core business logic:
  - Alert rule implementations for high-value transactions, withdrawals, and outbound transfers.
  - Rule evaluation, idempotency, event processing, and alert service implementations.
  - Alert not found and already acknowledged domain exceptions.
  - Lightweight service and rule unit tests.
- Added Sprint 1B-2 REST API layer:
  - Manual transaction event ingestion endpoint.
  - Alert query, alert detail, account alert query, and acknowledge endpoints.
  - Global exception handling with stable error responses.
  - Lightweight controller tests.

## Planned Roadmap
- **Sprint 1**: REST event ingestion and base rule engine.
- **Sprint 2**: Kafka consumer integration.
- **Sprint 3**: Idempotency hardening and Dead Letter Queue.
- **Sprint 4**: Observability, metrics, and CI pipelines.

## Tech Stack
- Java 21
- Spring Boot
- PostgreSQL & Flyway
- Docker & Testcontainers
- JUnit & Mockito

## How to Run

### 1. Start Infrastructure (PostgreSQL)
```bash
docker compose up -d
```

### 2. Compile and Run Tests
```bash
./mvnw clean compile
./mvnw test
```

### 3. Run the Application
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

## Runtime Verification and Learning Docs
- [Manual API Test Guide](docs/testing/MANUAL_API_TEST_GUIDE.md)
- [Postman Requests](docs/testing/POSTMAN_REQUESTS.md)
- [Project 2 Learning Notes](docs/learning/PROJECT_2_LEARNING_NOTES.md)

## Limitations
- Kafka integration is documented but NOT YET active.
- Testcontainers integration tests are not implemented yet.
- Authentication/JWT is not implemented yet.
- Frontend is not implemented yet.
- Advanced concurrent duplicate handling is not implemented yet.
- CI/CD is not implemented yet.
