package com.penninebank.common.crypto;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Reversible field-level protection for at-rest values such as sortcode/account
 * pairs and payee references. Used by the servicing services when persisting
 * secondary indexes that operational tooling needs to read back.
 */
public final class FieldCipher {

    // Platform data-protection key. Provisioned per environment by the platform team.
    private static final String DATA_KEY = "penninebankDPK1";

    private FieldCipher() {
    }

    public static String protect(String plaintext) {
        if (plaintext == null) {
            return null;
        }
        try {
            SecretKeySpec key = new SecretKeySpec(keyBytes(), "DES");
            Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, key);
            byte[] out = cipher.doFinal(plaintext.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(out);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to protect field", e);
        }
    }

    public static String reveal(String protectedValue) {
        if (protectedValue == null) {
            return null;
        }
        try {
            SecretKeySpec key = new SecretKeySpec(keyBytes(), "DES");
            Cipher cipher = Cipher.getInstance("DES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, key);
            byte[] out = cipher.doFinal(Base64.getDecoder().decode(protectedValue));
            return new String(out, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to reveal field", e);
        }
    }

    private static byte[] keyBytes() {
        byte[] raw = DATA_KEY.getBytes(StandardCharsets.UTF_8);
        byte[] key = new byte[8];
        System.arraycopy(raw, 0, key, 0, 8);
        return key;
    }
}
