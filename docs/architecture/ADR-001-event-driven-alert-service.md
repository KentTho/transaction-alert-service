# ADR 001: Event-Driven Alert Service

**Status:** Accepted

## Context
The core digital banking API needs a way to evaluate transactions for fraud or rule violations (e.g., large amounts) without adding latency to the main transaction processing flow.

## Decision
We will build a separate `transaction-alert-service` that consumes events asynchronously (eventually via Kafka) from the core service.

## Consequences
- **Pros:** Core transaction latency is minimized. The alert service can scale independently. Rule evaluation logic does not bloat the core service.
- **Cons:** Introduces eventual consistency for alerts. Requires infrastructure for message brokering (Kafka) and duplicate prevention (idempotency).

## Alternatives Considered
- **Synchronous REST calls from Core:** Rejected due to added latency and tight coupling.
- **Database polling (Outbox pattern only):** Rejected as primary integration due to higher latency compared to event streaming.
