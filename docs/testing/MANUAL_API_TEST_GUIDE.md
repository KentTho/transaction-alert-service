# Manual API Test Guide

## 1. Purpose
This guide helps manually verify the Project 2 REST MVP for Transaction Alert Service.

It covers runtime startup, transaction event ingestion, alert rule behavior, idempotency, alert queries, acknowledgement, and stable error responses.

## 2. Prerequisites
- Java 21
- Maven wrapper included in this repository
- Docker Desktop
- PostgreSQL via `docker-compose`
- `curl` / `curl.exe` or Postman

## 3. Start PostgreSQL
Start only the PostgreSQL service:

```bash
docker compose up -d postgres
```

Check container status:

```bash
docker compose ps
```

## 4. Run Spring Boot App
Run the app with the `dev` profile:

```bash
cmd.exe /c mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

The app uses Flyway to create the `alert_logs` and `processed_events` tables.

## 5. Base URL

```text
http://localhost:8081
```

## 6. Test Flow A - High-Value Transfer-Out Event
This event should trigger two alert rules:
- `HighValueTransactionRule`
- `TransferOutAlertRule`

```bash
curl.exe -i -X POST "http://localhost:8081/api/v1/test-events/transactions" ^
  -H "Content-Type: application/json" ^
  -d "{\"eventId\":\"evt-001\",\"sourceService\":\"savings-account-service\",\"transactionId\":1001,\"accountId\":1,\"relatedAccountId\":2,\"transactionType\":\"TRANSFER_OUT\",\"amount\":7000000,\"currency\":\"VND\",\"occurredAt\":\"2026-05-10T16:30:00\",\"description\":\"High value transfer out test\"}"
```

Expected:
- `200 OK`
- `alreadyProcessed`: `false`
- `alertCount`: `2`
- `alertIds`: contains two IDs

## 7. Test Flow B - Duplicate Event Idempotency
Send the same `evt-001` request again.

```bash
curl.exe -i -X POST "http://localhost:8081/api/v1/test-events/transactions" ^
  -H "Content-Type: application/json" ^
  -d "{\"eventId\":\"evt-001\",\"sourceService\":\"savings-account-service\",\"transactionId\":1001,\"accountId\":1,\"relatedAccountId\":2,\"transactionType\":\"TRANSFER_OUT\",\"amount\":7000000,\"currency\":\"VND\",\"occurredAt\":\"2026-05-10T16:30:00\",\"description\":\"High value transfer out test\"}"
```

Expected:
- `200 OK`
- `alreadyProcessed`: `true`
- `alertCount`: `0`
- no duplicate alerts created

## 8. Test Flow C - Withdrawal Event

```bash
curl.exe -i -X POST "http://localhost:8081/api/v1/test-events/transactions" ^
  -H "Content-Type: application/json" ^
  -d "{\"eventId\":\"evt-002\",\"sourceService\":\"savings-account-service\",\"transactionId\":1002,\"accountId\":1,\"relatedAccountId\":null,\"transactionType\":\"WITHDRAWAL\",\"amount\":500000,\"currency\":\"VND\",\"occurredAt\":\"2026-05-10T17:00:00\",\"description\":\"Withdrawal test\"}"
```

Expected:
- `200 OK`
- `alreadyProcessed`: `false`
- `alertCount`: `1`
- `WithdrawalAlertRule` triggers

## 9. Test Flow D - Query Alerts

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts"
```

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts?status=OPEN"
```

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts?severity=HIGH"
```

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts?alertType=HIGH_VALUE_TRANSACTION"
```

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts/accounts/1"
```

Expected:
- `200 OK`
- response body contains `alerts`
- `totalCount` matches the number of returned alerts

## 10. Test Flow E - Get Alert By ID
Use one ID returned from `alertIds` or `GET /api/v1/alerts`.

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts/1"
```

Expected:
- `200 OK`
- response contains alert details

## 11. Test Flow F - Acknowledge Alert
Use an alert ID whose status is `OPEN`.

```bash
curl.exe -i -X PATCH "http://localhost:8081/api/v1/alerts/1/acknowledge"
```

Expected:
- `200 OK`
- `status`: `ACKNOWLEDGED`
- `acknowledgedAt`: not null

If the same alert is acknowledged again:
- `409 Conflict`
- stable `ErrorResponse`

## 12. Test Flow G - Error Handling

### Invalid Body Validation

```bash
curl.exe -i -X POST "http://localhost:8081/api/v1/test-events/transactions" ^
  -H "Content-Type: application/json" ^
  -d "{\"eventId\":\"\",\"sourceService\":\"savings-account-service\",\"transactionId\":1003,\"accountId\":1,\"transactionType\":\"TRANSFER_OUT\",\"amount\":7000000,\"currency\":\"VND\",\"occurredAt\":\"2026-05-10T16:30:00\"}"
```

Expected:
- `400 Bad Request`
- `message`: `Validation failed`
- `validationErrors` contains `eventId`

### Invalid Enum In Body

```bash
curl.exe -i -X POST "http://localhost:8081/api/v1/test-events/transactions" ^
  -H "Content-Type: application/json" ^
  -d "{\"eventId\":\"evt-invalid-enum\",\"sourceService\":\"savings-account-service\",\"transactionId\":1004,\"accountId\":1,\"transactionType\":\"TRANSFER\",\"amount\":7000000,\"currency\":\"VND\",\"occurredAt\":\"2026-05-10T16:30:00\"}"
```

Expected:
- `400 Bad Request`
- `message`: `Invalid request body`

### Invalid Query Enum

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts?status=INVALID_STATUS"
```

Expected:
- `400 Bad Request`
- `message`: `Invalid request parameter`
- `validationErrors` contains `status`

### Invalid Path Variable

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts/abc"
```

Expected:
- `400 Bad Request`
- `message`: `Invalid request parameter`
- `validationErrors` contains `id`

### Not Found Alert

```bash
curl.exe -i "http://localhost:8081/api/v1/alerts/999999"
```

Expected:
- `404 Not Found`
- stable `ErrorResponse`

## 13. What to Screenshot for Portfolio
- successful POST event response
- duplicate event idempotency response
- `GET /api/v1/alerts` response
- acknowledge alert response
- validation error response
- Maven test result showing `37` tests passed
