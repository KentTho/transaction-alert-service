# Product Backlog

## Sprint 1: REST Event Ingestion & Basic Rules
**Story 1.1: REST Event Ingestion**
- *As a system, I want to ingest transaction events via a REST API so that I can process them without Kafka initially.*
- *Acceptance Criteria:* Endpoint `/api/v1/events` exists, validates `TransactionEvent` schema, and returns 202 Accepted.

**Story 1.2: Alert Rule Engine Foundation**
- *As a compliance officer, I want basic rules evaluated on incoming transactions.*
- *Acceptance Criteria:* Detect large transactions (> 10000) and generate an `alert_log`.

**Story 1.3: Alert Query APIs**
- *As a support agent, I want to retrieve recent alerts.*
- *Acceptance Criteria:* Endpoint `/api/v1/alerts` supports pagination and filtering by status.

## Sprint 2: Kafka Integration
**Story 2.1: Kafka Consumer**
- *As a system, I want to consume events from a Kafka topic asynchronously.*
- *Acceptance Criteria:* Kafka listener configured, integrates with the rule engine, handles deserialization.

## Sprint 3: Resiliency
**Story 3.1: Idempotency Hardening**
- *As a system, I want to prevent duplicate processing of the same event ID.*
- *Acceptance Criteria:* Use `processed_events` table to ensure exactly-once processing semantics.

**Story 3.2: Dead Letter Queue (DLQ)**
- *As a system administrator, I want failed events to be routed to a DLQ.*
- *Acceptance Criteria:* Failed Kafka consumption routes to a dead-letter topic/table for manual review.

## Sprint 4: Observability
**Story 4.1: Observability and CI**
- *As an operator, I want metrics and structured logs.*
- *Acceptance Criteria:* Prometheus metrics exposed, structured JSON logging, CI pipeline for tests.
