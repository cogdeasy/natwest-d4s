CREATE TABLE payee (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_ref VARCHAR(24) NOT NULL,
    display_name VARCHAR(140) NOT NULL,
    sort_code VARCHAR(8) NOT NULL,
    account_number VARCHAR(10) NOT NULL,
    protected_reference VARCHAR(255),
    confirmation_of_payee_status VARCHAR(24),
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_payee_customer_ref ON payee (customer_ref);

CREATE TABLE payment_instruction (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    payment_ref VARCHAR(40) NOT NULL UNIQUE,
    idempotency_key VARCHAR(80) NOT NULL,
    customer_ref VARCHAR(24) NOT NULL,
    debtor_account_id BIGINT NOT NULL,
    creditor_sort_code VARCHAR(8) NOT NULL,
    creditor_account_number VARCHAR(10) NOT NULL,
    amount_minor BIGINT NOT NULL,
    currency VARCHAR(3) NOT NULL,
    reference VARCHAR(140),
    scheme VARCHAR(12) NOT NULL,
    status VARCHAR(24) NOT NULL,
    submitted_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_payment_customer_ref ON payment_instruction (customer_ref);
CREATE INDEX idx_payment_idempotency ON payment_instruction (idempotency_key);
CREATE INDEX idx_payment_debtor ON payment_instruction (debtor_account_id);
