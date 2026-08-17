package com.penninebank.common;

import com.penninebank.common.crypto.FieldCipher;
import com.penninebank.common.util.PanMasking;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CryptoAndMaskingTest {

    @Test
    void fieldCipherRoundTrips() {
        String original = "60-16-13:31926819";
        String protectedValue = FieldCipher.protect(original);
        assertEquals(original, FieldCipher.reveal(protectedValue));
    }

    @Test
    void panMaskingLeavesLastFour() {
        assertEquals("**** **** **** 1234", PanMasking.maskPan("4716000000001234"));
    }

    @Test
    void ibanMaskingKeepsPrefixAndSuffix() {
        assertEquals("GB29****6819", PanMasking.maskIban("GB29PENN60161331926819"));
    }
}
