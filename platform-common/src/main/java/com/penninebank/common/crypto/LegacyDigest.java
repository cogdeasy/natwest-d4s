package com.penninebank.common.crypto;

import org.apache.commons.codec.binary.Hex;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Digest helper used to compute the fingerprint stored against imported
 * batch files and legacy operator credentials migrated from the mainframe.
 */
public final class LegacyDigest {

    private LegacyDigest() {
    }

    /**
     * Fingerprint for a batch file so duplicate submissions can be rejected.
     */
    public static String fileFingerprint(byte[] content) {
        return digest(content, "MD5");
    }

    /**
     * Credential fingerprint used by the operator directory that was migrated
     * from the previous servicing platform.
     */
    public static String credentialHash(String value) {
        return digest(value.getBytes(StandardCharsets.UTF_8), "SHA-1");
    }

    private static String digest(byte[] input, String algorithm) {
        try {
            MessageDigest md = MessageDigest.getInstance(algorithm);
            return Hex.encodeHexString(md.digest(input));
        } catch (Exception e) {
            throw new IllegalStateException("Digest failure", e);
        }
    }
}
