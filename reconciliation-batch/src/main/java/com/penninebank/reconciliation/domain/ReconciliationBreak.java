package com.penninebank.reconciliation.domain;

import java.math.BigDecimal;

/**
 * A mismatch between an instruction held on the platform and the corresponding
 * scheme settlement line. Breaks are written to the reconciliation table for
 * the operations team to investigate the next working day.
 */
public class ReconciliationBreak {

    public enum Kind {
        MISSING_ON_PLATFORM,
        MISSING_AT_SCHEME,
        AMOUNT_MISMATCH,
        STATUS_MISMATCH
    }

    private final String paymentRef;
    private final Kind kind;
    private final BigDecimal platformAmount;
    private final BigDecimal schemeAmount;

    public ReconciliationBreak(String paymentRef, Kind kind, BigDecimal platformAmount,
                               BigDecimal schemeAmount) {
        this.paymentRef = paymentRef;
        this.kind = kind;
        this.platformAmount = platformAmount;
        this.schemeAmount = schemeAmount;
    }

    public String getPaymentRef() {
        return paymentRef;
    }

    public Kind getKind() {
        return kind;
    }

    public BigDecimal getPlatformAmount() {
        return platformAmount;
    }

    public BigDecimal getSchemeAmount() {
        return schemeAmount;
    }
}
