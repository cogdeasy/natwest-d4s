package com.penninebank.payments.web;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.time.LocalDate;

public class StandingOrderRequest {

    @NotNull
    private Long debtorAccountId;

    @NotNull
    private Long payeeId;

    @NotNull
    @Positive
    private Long amountMinor;

    @NotNull
    private String frequency;

    @NotNull
    private LocalDate nextRunDate;

    private LocalDate finalRunDate;

    private String reference;

    public Long getDebtorAccountId() {
        return debtorAccountId;
    }

    public void setDebtorAccountId(Long debtorAccountId) {
        this.debtorAccountId = debtorAccountId;
    }

    public Long getPayeeId() {
        return payeeId;
    }

    public void setPayeeId(Long payeeId) {
        this.payeeId = payeeId;
    }

    public Long getAmountMinor() {
        return amountMinor;
    }

    public void setAmountMinor(Long amountMinor) {
        this.amountMinor = amountMinor;
    }

    public String getFrequency() {
        return frequency;
    }

    public void setFrequency(String frequency) {
        this.frequency = frequency;
    }

    public LocalDate getNextRunDate() {
        return nextRunDate;
    }

    public void setNextRunDate(LocalDate nextRunDate) {
        this.nextRunDate = nextRunDate;
    }

    public LocalDate getFinalRunDate() {
        return finalRunDate;
    }

    public void setFinalRunDate(LocalDate finalRunDate) {
        this.finalRunDate = finalRunDate;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }
}
