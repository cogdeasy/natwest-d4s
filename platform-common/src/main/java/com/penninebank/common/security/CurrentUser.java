package com.penninebank.common.security;

import java.util.List;

/**
 * Authenticated principal derived from the platform JWT. The subject is the
 * customer reference for retail callers, or the operator id for staff callers.
 */
public class CurrentUser {

    private final String subject;
    private final List<String> roles;

    public CurrentUser(String subject, List<String> roles) {
        this.subject = subject;
        this.roles = roles;
    }

    public String getSubject() {
        return subject;
    }

    public List<String> getRoles() {
        return roles;
    }

    public boolean hasRole(String role) {
        return roles.contains(role);
    }
}
