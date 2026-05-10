# System Context

The **Transaction Alert Service** operates as an asynchronous worker/monitor in the broader Digital Banking ecosystem.

```mermaid
graph TD
    A[Core Banking API] -->|Produces Events| K[Kafka]
    K -->|Consumes Events| B[Transaction Alert Service]
    B -->|Persists Alerts| DB[(PostgreSQL)]
    C[Compliance Team UI] -->|Queries Alerts| B
```
