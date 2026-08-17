CREATE TABLE kyc_document (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    customer_id BIGINT NOT NULL,
    doc_type VARCHAR(40) NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    storage_path VARCHAR(1024) NOT NULL,
    content_type VARCHAR(100),
    size_bytes BIGINT,
    uploaded_by VARCHAR(64),
    uploaded_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_kyc_customer FOREIGN KEY (customer_id) REFERENCES customer (id)
);

CREATE INDEX idx_kyc_customer ON kyc_document (customer_id);
