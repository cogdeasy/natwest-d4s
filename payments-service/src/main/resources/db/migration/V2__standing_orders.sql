CREATE TABLE standing_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_ref VARCHAR(24) NOT NULL,
    debtor_account_id BIGINT NOT NULL,
    payee_id BIGINT NOT NULL,
    amount_minor BIGINT NOT NULL,
    frequency VARCHAR(16) NOT NULL,
    next_run_date DATE NOT NULL,
    final_run_date DATE,
    reference VARCHAR(140),
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_standing_order_due ON standing_order (next_run_date, active);
