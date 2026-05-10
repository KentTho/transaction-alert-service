# Project Charter: Transaction Alert Service

## 1. Problem
In a real digital banking platform, the core banking service (Savings Account Service) should not synchronously handle transaction alerting, compliance monitoring, or suspicious transaction detection, as it would impact performance and reliability.

## 2. Users
- Compliance Officers
- Customer Support Teams
- System Administrators

## 3. Business Value
- Enables asynchronous decoupling of core transaction processing from monitoring.
- Provides a dedicated engine for detecting fraudulent or suspicious activities based on customizable rules.
- Improves overall platform resilience.

## 4. Service Boundary
**In Scope:**
- Ingesting transaction events (REST initially, Kafka later).
- Evaluating transactions against alert rules.
- Storing generated alerts in the database.
- Exposing REST APIs for querying and acknowledging alerts.
- Idempotent processing of incoming events.

**Out of Scope:**
- Creating or managing bank accounts.
- Processing monetary transactions (deposits, withdrawals, transfers).
- Frontend UI development.
- Synchronous block/allow of transactions (purely asynchronous alerting).
