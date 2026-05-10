# REST API Specification

*(To be implemented in Sprint 1)*

## 1. Ingest Event
`POST /api/v1/events`
- Accepts a `TransactionEvent` JSON payload.
- Returns `202 Accepted`.

## 2. Query Alerts
`GET /api/v1/alerts`
- Supports pagination (`page`, `size`) and filtering by `status` or `accountId`.
- Returns a list of alerts.
