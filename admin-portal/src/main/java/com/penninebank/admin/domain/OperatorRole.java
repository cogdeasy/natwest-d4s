package com.penninebank.admin.domain;

/**
 * Entitlement roles used by the servicing portal. The mapping onto Spring
 * Security authorities adds the {@code ROLE_} prefix.
 */
public enum OperatorRole {

    /** First line servicing agent; read-only on customer data. */
    SERVICING_AGENT,

    /** Payment operations; can release and recall payment instructions. */
    OPERATIONS,

    /** Financial crime analyst; can view KYC evidence and case notes. */
    FINCRIME_ANALYST,

    /** Platform administrator; can provision operators and change entitlements. */
    PLATFORM_ADMIN
}
