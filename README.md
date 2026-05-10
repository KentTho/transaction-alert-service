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
- **Note:** Runtime business flow is not implemented yet.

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

## Limitations
- REST event ingestion endpoint is not implemented yet.
- Alert rule implementations are not implemented yet.
- Event processing business flow is not implemented yet.
- Alert query APIs are not implemented yet.
- Kafka integration is documented but NOT YET active.
- Idempotency logic implementation is not implemented yet.
- Testcontainers integration tests are not implemented yet.
