CREATE TABLE alert_logs (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR NOT NULL,
    account_id BIGINT NOT NULL,
    transaction_id BIGINT,
    transaction_type VARCHAR NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(10) NOT NULL,
    alert_type VARCHAR NOT NULL,
    severity VARCHAR NOT NULL,
    message VARCHAR(500) NOT NULL,
    status VARCHAR NOT NULL,
    created_at TIMESTAMP NOT NULL,
    acknowledged_at TIMESTAMP
);

CREATE TABLE processed_events (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR NOT NULL UNIQUE,
    source_service VARCHAR NOT NULL,
    event_type VARCHAR NOT NULL,
    processing_status VARCHAR NOT NULL,
    processed_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_alert_logs_account_created_at ON alert_logs(account_id, created_at);
CREATE INDEX idx_alert_logs_status_created_at ON alert_logs(status, created_at);
CREATE INDEX idx_processed_events_event_id ON processed_events(event_id);
