CREATE TABLE webhook_subscription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    corporate_ref VARCHAR(24) NOT NULL,
    callback_url VARCHAR(512) NOT NULL,
    event_type VARCHAR(48) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_webhook_corporate_ref ON webhook_subscription (corporate_ref);
