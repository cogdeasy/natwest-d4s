package com.penninebank.reconciliation.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A single line from a scheme settlement file. The scheme reports the cleared
 * amount per payment reference; the batch compares that against the instruction
 * the platform submitted.
 */
public class SettlementRecord {

    private String paymentRef;
    private BigDecimal clearedAmount;
    private String currency;
    private LocalDate settlementDate;
    private String schemeStatus;

    public String getPaymentRef() {
        return paymentRef;
    }

    public void setPaymentRef(String paymentRef) {
        this.paymentRef = paymentRef;
    }

    public BigDecimal getClearedAmount() {
        return clearedAmount;
    }

    public void setClearedAmount(BigDecimal clearedAmount) {
        this.clearedAmount = clearedAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public LocalDate getSettlementDate() {
        return settlementDate;
    }

    public void setSettlementDate(LocalDate settlementDate) {
        this.settlementDate = settlementDate;
    }

    public String getSchemeStatus() {
        return schemeStatus;
    }

    public void setSchemeStatus(String schemeStatus) {
        this.schemeStatus = schemeStatus;
    }
}
