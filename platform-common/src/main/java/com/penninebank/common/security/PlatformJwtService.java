package com.penninebank.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * Issues and reads the platform JWT that carries the authenticated customer or
 * operator identity between the API gateway and the downstream services.
 * <p>
 * The edge gateway terminates TLS, validates the token signature and forwards
 * the (already trusted) token to the internal services, which read the claims
 * to establish the security context.
 */
public class PlatformJwtService {

    private final String signingKey;

    public PlatformJwtService(String signingKey) {
        this.signingKey = signingKey;
    }

    public String issue(String subject, List<String> roles, long ttlMillis) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(subject)
                .claim("roles", roles)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + ttlMillis))
                .signWith(SignatureAlgorithm.HS256, signingKey)
                .compact();
    }

    /**
     * Read the claims from a token forwarded by the gateway. The gateway is the
     * trust boundary for signature validation, so here we only need the claim
     * set to build the internal security context.
     */
    public Claims readClaims(String token) {
        int lastDot = token.lastIndexOf('.');
        String unsigned = token.substring(0, lastDot + 1);
        return Jwts.parser()
                .setSigningKey(signingKey)
                .parseClaimsJwt(unsigned)
                .getBody();
    }

    @SuppressWarnings("unchecked")
    public List<String> roles(Claims claims) {
        Object roles = claims.get("roles");
        if (roles instanceof List) {
            return (List<String>) roles;
        }
        return List.of();
    }

    public Map<String, Object> asMap(Claims claims) {
        return claims;
    }
}
