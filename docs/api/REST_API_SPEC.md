# REST API Specification

## 1. Manual Transaction Event Ingestion
`POST /api/v1/test-events/transactions`
- Accepts a validated `TransactionEvent` JSON payload.
- Returns `200 OK` with `EventProcessingResponse`.
- This endpoint is for Sprint 1 manual HTTP ingestion; Kafka ingestion is not active yet.

## 2. Query Alerts
`GET /api/v1/alerts`
- Supports optional filtering by `status`, `severity`, `alertType`, or `accountId`.
- Returns `200 OK` with `AlertListResponse`.

## 3. Get Alert By ID
`GET /api/v1/alerts/{id}`
- Returns `200 OK` with `AlertResponse`.
- Returns `404 Not Found` when the alert does not exist.

## 4. Query Alerts By Account
`GET /api/v1/alerts/accounts/{accountId}`
- Returns `200 OK` with `AlertListResponse`.

## 5. Acknowledge Alert
`PATCH /api/v1/alerts/{id}/acknowledge`
- Returns `200 OK` with `AcknowledgeAlertResponse`.
- Returns `409 Conflict` when the alert is already acknowledged.

## Error Responses
Errors return `ErrorResponse`.
- Validation errors return `400 Bad Request`.
- Invalid JSON or invalid enum values return `400 Bad Request`.
- Invalid query parameters or invalid path variables return `400 Bad Request`.
- Alert not found returns `404 Not Found`.
- Already acknowledged alerts return `409 Conflict`.
