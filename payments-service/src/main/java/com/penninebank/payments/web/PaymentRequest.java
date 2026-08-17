package com.penninebank.payments.web;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

public class PaymentRequest {

    @NotBlank
    private String idempotencyKey;

    @NotNull
    private Long debtorAccountId;

    @NotBlank
    private String creditorSortCode;

    @NotBlank
    private String creditorAccountNumber;

    @NotNull
    @Positive
    private Long amountMinor;

    private String currency = "GBP";

    private String reference;

    private String scheme = "FPS";

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public Long getDebtorAccountId() {
        return debtorAccountId;
    }

    public void setDebtorAccountId(Long debtorAccountId) {
        this.debtorAccountId = debtorAccountId;
    }

    public String getCreditorSortCode() {
        return creditorSortCode;
    }

    public void setCreditorSortCode(String creditorSortCode) {
        this.creditorSortCode = creditorSortCode;
    }

    public String getCreditorAccountNumber() {
        return creditorAccountNumber;
    }

    public void setCreditorAccountNumber(String creditorAccountNumber) {
        this.creditorAccountNumber = creditorAccountNumber;
    }

    public Long getAmountMinor() {
        return amountMinor;
    }

    public void setAmountMinor(Long amountMinor) {
        this.amountMinor = amountMinor;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public String getScheme() {
        return scheme;
    }

    public void setScheme(String scheme) {
        this.scheme = scheme;
    }
}
