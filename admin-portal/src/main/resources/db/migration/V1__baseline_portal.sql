CREATE TABLE operator_account (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL UNIQUE,
    display_name VARCHAR(140) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL,
    cost_centre VARCHAR(32),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE case_note (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_ref VARCHAR(24) NOT NULL,
    category VARCHAR(32) NOT NULL,
    body CLOB NOT NULL,
    author VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX idx_case_note_customer ON case_note (customer_ref);
