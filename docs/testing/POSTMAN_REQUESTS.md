# Postman Requests

Use this document as a Postman-friendly checklist. Create an environment variable:

```text
baseUrl = http://localhost:8081
```

## 1. High-Value Transfer-Out Event
- Method: `POST`
- URL: `{{baseUrl}}/api/v1/test-events/transactions`
- Headers:
  - `Content-Type: application/json`
- Body:

```json
{
  "eventId": "evt-001",
  "sourceService": "savings-account-service",
  "transactionId": 1001,
  "accountId": 1,
  "relatedAccountId": 2,
  "transactionType": "TRANSFER_OUT",
  "amount": 7000000,
  "currency": "VND",
  "occurredAt": "2026-05-10T16:30:00",
  "description": "High value transfer out test"
}
```

- Expected result: `200 OK`, `alreadyProcessed=false`, `alertCount=2`
- Notes: triggers high-value and transfer-out alerts.

## 2. Duplicate Event Idempotency
- Method: `POST`
- URL: `{{baseUrl}}/api/v1/test-events/transactions`
- Headers:
  - `Content-Type: application/json`
- Body: reuse the same body from request 1.
- Expected result: `200 OK`, `alreadyProcessed=true`, `alertCount=0`
- Notes: verifies idempotency for duplicate `eventId`.

## 3. Withdrawal Event
- Method: `POST`
- URL: `{{baseUrl}}/api/v1/test-events/transactions`
- Headers:
  - `Content-Type: application/json`
- Body:

```json
{
  "eventId": "evt-002",
  "sourceService": "savings-account-service",
  "transactionId": 1002,
  "accountId": 1,
  "relatedAccountId": null,
  "transactionType": "WITHDRAWAL",
  "amount": 500000,
  "currency": "VND",
  "occurredAt": "2026-05-10T17:00:00",
  "description": "Withdrawal test"
}
```

- Expected result: `200 OK`, `alreadyProcessed=false`, `alertCount=1`
- Notes: triggers withdrawal alert.

## 4. Query All Alerts
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts`
- Headers: none required
- Body: none
- Expected result: `200 OK`, `alerts`, `totalCount`

## 5. Query Alerts By Status
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts?status=OPEN`
- Headers: none required
- Body: none
- Expected result: `200 OK`

## 6. Query Alerts By Severity
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts?severity=HIGH`
- Headers: none required
- Body: none
- Expected result: `200 OK`

## 7. Query Alerts By Alert Type
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts?alertType=HIGH_VALUE_TRANSACTION`
- Headers: none required
- Body: none
- Expected result: `200 OK`

## 8. Query Alerts By Account
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts/accounts/1`
- Headers: none required
- Body: none
- Expected result: `200 OK`

## 9. Get Alert By ID
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts/{{alertId}}`
- Headers: none required
- Body: none
- Expected result: `200 OK`
- Notes: set `alertId` from a previous `alertIds` value or query response.

## 10. Acknowledge Alert
- Method: `PATCH`
- URL: `{{baseUrl}}/api/v1/alerts/{{alertId}}/acknowledge`
- Headers: none required
- Body: none
- Expected result: `200 OK`, `status=ACKNOWLEDGED`, `acknowledgedAt` not null

## 11. Invalid Body Validation
- Method: `POST`
- URL: `{{baseUrl}}/api/v1/test-events/transactions`
- Headers:
  - `Content-Type: application/json`
- Body:

```json
{
  "eventId": "",
  "sourceService": "savings-account-service",
  "transactionId": 1003,
  "accountId": 1,
  "transactionType": "TRANSFER_OUT",
  "amount": 7000000,
  "currency": "VND",
  "occurredAt": "2026-05-10T16:30:00"
}
```

- Expected result: `400 Bad Request`, `message=Validation failed`

## 12. Invalid Enum In Body
- Method: `POST`
- URL: `{{baseUrl}}/api/v1/test-events/transactions`
- Headers:
  - `Content-Type: application/json`
- Body:

```json
{
  "eventId": "evt-invalid-enum",
  "sourceService": "savings-account-service",
  "transactionId": 1004,
  "accountId": 1,
  "transactionType": "TRANSFER",
  "amount": 7000000,
  "currency": "VND",
  "occurredAt": "2026-05-10T16:30:00"
}
```

- Expected result: `400 Bad Request`, `message=Invalid request body`

## 13. Invalid Query Enum
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts?status=INVALID_STATUS`
- Headers: none required
- Body: none
- Expected result: `400 Bad Request`, `message=Invalid request parameter`

## 14. Invalid Path Variable
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts/abc`
- Headers: none required
- Body: none
- Expected result: `400 Bad Request`, `message=Invalid request parameter`

## 15. Not Found Alert
- Method: `GET`
- URL: `{{baseUrl}}/api/v1/alerts/999999`
- Headers: none required
- Body: none
- Expected result: `404 Not Found`
