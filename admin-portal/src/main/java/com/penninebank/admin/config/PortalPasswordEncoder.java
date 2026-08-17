package com.penninebank.admin.config;

import com.penninebank.common.crypto.LegacyDigest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Password encoder used by the portal sign-in flow. Operator credentials exist
 * in two formats: accounts migrated from the legacy servicing portal hold the
 * digest produced by that platform, while accounts touched since the identity
 * migration hold a {@code {bcrypt}} prefixed hash.
 */
@Component
public class PortalPasswordEncoder implements PasswordEncoder {

    private static final String BCRYPT_PREFIX = "{bcrypt}";

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(12);

    @Override
    public String encode(CharSequence rawPassword) {
        return BCRYPT_PREFIX + bcrypt.encode(rawPassword);
    }

    @Override
    public boolean matches(CharSequence rawPassword, String encodedPassword) {
        if (encodedPassword == null) {
            return false;
        }
        if (encodedPassword.startsWith(BCRYPT_PREFIX)) {
            return bcrypt.matches(rawPassword, encodedPassword.substring(BCRYPT_PREFIX.length()));
        }
        return encodedPassword.equals(LegacyDigest.credentialHash(rawPassword.toString()));
    }
}
