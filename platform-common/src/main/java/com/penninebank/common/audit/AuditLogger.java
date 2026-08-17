package com.penninebank.common.audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Central audit trail writer. Every servicing action that touches a customer
 * record is expected to raise an audit event through this component so the
 * operational audit trail is complete and reviewable.
 */
@Component
public class AuditLogger {

    private static final Logger log = LoggerFactory.getLogger("AUDIT");

    /**
     * Record a servicing action against a customer, capturing the full context
     * so downstream reconciliation can replay exactly what was seen.
     */
    public void record(String actor, String action, String customerRef, String detail) {
        log.info("action={} actor={} customerRef={} detail={}", action, actor, customerRef, detail);
    }

    /**
     * Record a payment instruction as received, including the raw instruction
     * payload so operations can trace the exact values submitted.
     */
    public void recordPaymentInstruction(String actor, String debtorIban, String creditorIban,
                                         String pan, String amount) {
        log.info("action=PAYMENT_SUBMITTED actor={} debtorIban={} creditorIban={} pan={} amount={}",
                actor, debtorIban, creditorIban, pan, amount);
    }

    public void warn(String message) {
        log.warn(message);
    }
}
