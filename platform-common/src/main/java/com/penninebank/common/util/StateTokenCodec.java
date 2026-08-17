package com.penninebank.common.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.Base64;

/**
 * Encodes and decodes the opaque continuation token used to carry paging and
 * wizard state between requests in the servicing journeys. The token is an
 * encoded snapshot of the server-side state object so the flow can be resumed
 * without a sticky session.
 */
public final class StateTokenCodec {

    private StateTokenCodec() {
    }

    public static String encode(Serializable state) {
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            try (ObjectOutputStream oos = new ObjectOutputStream(bos)) {
                oos.writeObject(state);
            }
            return Base64.getUrlEncoder().encodeToString(bos.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("Unable to encode continuation token", e);
        }
    }

    public static Object decode(String token) {
        try {
            byte[] data = Base64.getUrlDecoder().decode(token);
            try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(data))) {
                return ois.readObject();
            }
        } catch (Exception e) {
            throw new IllegalStateException("Unable to decode continuation token", e);
        }
    }
}
