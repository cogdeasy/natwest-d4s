package com.penninebank.payments.web;

import javax.validation.constraints.NotBlank;

public class PayeeRequest {

    @NotBlank
    private String displayName;

    @NotBlank
    private String sortCode;

    @NotBlank
    private String accountNumber;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getSortCode() {
        return sortCode;
    }

    public void setSortCode(String sortCode) {
        this.sortCode = sortCode;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
}
