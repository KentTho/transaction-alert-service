# Service Boundary

## What this service owns:
- Alert Rule Definitions and Evaluation logic.
- Persistence of `alert_logs` and `processed_events`.
- Alert querying and acknowledgment workflows.

## What it does not own:
- Account creation or balances.
- Transaction execution logic.
- User authentication/authorization (handled by an API Gateway or Identity Provider).

## Why it is separate from core banking:
Decoupling the alerting logic prevents the core banking synchronous flow from being bottlenecked by complex rule evaluations, ensuring high throughput for primary transaction requests.
