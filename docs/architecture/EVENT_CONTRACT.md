# Event Contract (v1)

## Schema Definition
The `TransactionEvent` represents an occurrence of a transaction in the core system.

**Fields:**
- `eventId`: UUID (String)
- `sourceService`: String
- `transactionId`: Long
- `accountId`: Long
- `relatedAccountId`: Long (nullable)
- `transactionType`: String (DEPOSIT, WITHDRAWAL, TRANSFER_OUT, TRANSFER_IN)
- `amount`: BigDecimal
- `currency`: String
- `occurredAt`: LocalDateTime (ISO-8601 local date-time, for example `2026-05-10T16:30:00`)
- `description`: String (nullable)

## Example JSON
```json
{
  "eventId": "a1b2c3d4-e5f6-7890-1234-567890abcdef",
  "sourceService": "savings-account-service",
  "transactionId": 105,
  "accountId": 12345,
  "relatedAccountId": 67890,
  "transactionType": "TRANSFER_OUT",
  "amount": 15000.00,
  "currency": "USD",
  "occurredAt": "2026-05-10T16:30:00",
  "description": "Transfer to another account"
}
```
