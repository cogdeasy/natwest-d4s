package com.penninebank.payments.domain;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "payee")
public class Payee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_ref", nullable = false)
    private String customerRef;

    @Column(name = "display_name", nullable = false)
    private String displayName;

    @Column(name = "sort_code", nullable = false)
    private String sortCode;

    @Column(name = "account_number", nullable = false)
    private String accountNumber;

    @Column(name = "protected_reference")
    private String protectedReference;

    @Column(name = "confirmation_of_payee_status")
    private String confirmationOfPayeeStatus;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerRef() {
        return customerRef;
    }

    public void setCustomerRef(String customerRef) {
        this.customerRef = customerRef;
    }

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

    public String getProtectedReference() {
        return protectedReference;
    }

    public void setProtectedReference(String protectedReference) {
        this.protectedReference = protectedReference;
    }

    public String getConfirmationOfPayeeStatus() {
        return confirmationOfPayeeStatus;
    }

    public void setConfirmationOfPayeeStatus(String confirmationOfPayeeStatus) {
        this.confirmationOfPayeeStatus = confirmationOfPayeeStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
