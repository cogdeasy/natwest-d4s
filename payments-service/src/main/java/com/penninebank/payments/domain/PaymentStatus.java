package com.penninebank.payments.domain;

public enum PaymentStatus {
    ACCEPTED,
    PENDING_LIMIT_CHECK,
    SETTLED,
    RETURNED,
    REJECTED
}
