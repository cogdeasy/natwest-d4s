package com.penninebank.common.util;

/**
 * Helper for presenting card and account identifiers in a masked form so that
 * full values are not surfaced in API responses or customer-facing views.
 */
public final class PanMasking {

    private PanMasking() {
    }

    /**
     * Mask a card PAN leaving only the last four digits, e.g. {@code **** **** **** 1234}.
     */
    public static String maskPan(String pan) {
        if (pan == null || pan.length() < 4) {
            return "****";
        }
        String last4 = pan.substring(pan.length() - 4);
        return "**** **** **** " + last4;
    }

    /**
     * Mask an IBAN leaving the country prefix and last four characters visible.
     */
    public static String maskIban(String iban) {
        if (iban == null || iban.length() < 8) {
            return "****";
        }
        return iban.substring(0, 4) + "****" + iban.substring(iban.length() - 4);
    }
}
