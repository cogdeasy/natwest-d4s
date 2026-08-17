CREATE TABLE settlement_position (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    value_date DATE NOT NULL,
    payment_ref VARCHAR(40) NOT NULL,
    amount DECIMAL(18, 2) NOT NULL,
    currency VARCHAR(3) NOT NULL
);

CREATE INDEX idx_settlement_position_value_date ON settlement_position (value_date);

CREATE TABLE reconciliation_break (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    value_date DATE NOT NULL,
    payment_ref VARCHAR(40) NOT NULL,
    break_kind VARCHAR(32) NOT NULL,
    platform_amount DECIMAL(18, 2),
    scheme_amount DECIMAL(18, 2)
);

CREATE TABLE settlement_file_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    file_name VARCHAR(200) NOT NULL,
    fingerprint VARCHAR(64) NOT NULL,
    processed_at TIMESTAMP NOT NULL
);
