# Database Schema

## Tables
1. **`alert_logs`**: Stores the generated alerts resulting from rule evaluation.
   - Used for querying and acknowledging alerts by compliance teams.
   - Partitioned by time (in future iterations).

2. **`processed_events`**: Tracks processed event IDs to ensure idempotency.
   - Primary defense against duplicate Kafka message delivery.
